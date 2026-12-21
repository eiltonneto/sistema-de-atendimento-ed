package clinica.web;

import clinica.service.ClinicaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Teste de integração: sobe o servidor real numa porta livre e faz chamadas HTTP de verdade. */
class ClinicaWebServerTest {
    private ClinicaWebServer servidor;
    private HttpClient cliente;
    private String base;

    @BeforeEach
    void subirServidor() throws IOException {
        servidor = new ClinicaWebServer(new ClinicaService(), 0);
        servidor.iniciar();
        base = "http://localhost:" + servidor.getPorta();
        cliente = HttpClient.newBuilder().proxy(java.net.ProxySelector.of(null)).build();
    }

    @AfterEach
    void pararServidor() {
        servidor.parar();
    }

    private HttpResponse<String> get(String caminho) throws Exception {
        return cliente.send(HttpRequest.newBuilder(URI.create(base + caminho)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String caminho, String corpo) throws Exception {
        return cliente.send(HttpRequest.newBuilder(URI.create(base + caminho))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(corpo)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static String paciente(String nome, String prioridade) {
        return "{\"nome\":\"" + nome + "\",\"motivoConsulta\":\"Consulta\",\"prioridade\":\"" + prioridade + "\"}";
    }

    @Test
    void servePaginaInicial() throws Exception {
        HttpResponse<String> r = get("/");
        assertEquals(200, r.statusCode());
        assertTrue(r.headers().firstValue("Content-Type").orElse("").startsWith("text/html"));
        assertTrue(r.body().contains("Clínica Médica"));
    }

    @Test
    void cadastraEBuscaPaciente() throws Exception {
        HttpResponse<String> criado = post("/api/pacientes", paciente("Ana", "Normal"));
        assertEquals(201, criado.statusCode());
        assertTrue(criado.body().contains("\"id\":1"));

        HttpResponse<String> busca = get("/api/pacientes/1");
        assertEquals(200, busca.statusCode());
        assertTrue(busca.body().contains("\"nome\":\"Ana\""));
        assertEquals(404, get("/api/pacientes/99").statusCode());
        assertEquals(400, get("/api/pacientes/abc").statusCode());
    }

    @Test
    void validaCorpoDaRequisicao() throws Exception {
        assertEquals(400, post("/api/pacientes", "nao-json").statusCode());
        assertEquals(400, post("/api/pacientes", paciente("", "Normal")).statusCode());
        assertEquals(400, post("/api/pacientes", paciente("Ana", "Roxa")).statusCode());
        assertEquals(400, post("/api/pacientes", "{\"nome\":123}").statusCode());
        assertEquals(400, post("/api/pacientes", "{\"nome\":\"Ana\",\"id\":\"x\"}").statusCode());
    }

    @Test
    void idRepetidoRetorna409() throws Exception {
        post("/api/pacientes", "{\"nome\":\"Ana\",\"id\":5,\"motivoConsulta\":\"x\",\"prioridade\":\"Normal\"}");
        HttpResponse<String> repetido =
                post("/api/pacientes", "{\"nome\":\"Bia\",\"id\":5,\"motivoConsulta\":\"x\",\"prioridade\":\"Normal\"}");
        assertEquals(409, repetido.statusCode());
    }

    @Test
    void fluxoCompletoDeAtendimento() throws Exception {
        post("/api/pacientes", paciente("Ana", "Normal"));       // id 1
        post("/api/pacientes", paciente("Bruno", "Emergência")); // id 2
        assertEquals(200, post("/api/fila/1", "").statusCode());
        assertEquals(200, post("/api/fila/2", "").statusCode());
        assertEquals(409, post("/api/fila/1", "").statusCode());

        String fila = get("/api/fila").body();
        assertTrue(fila.indexOf("Bruno") < fila.indexOf("Ana"), "emergência deve vir primeiro: " + fila);

        HttpResponse<String> chamado = post("/api/fila/chamar", "");
        assertEquals(200, chamado.statusCode());
        assertTrue(chamado.body().contains("Atendendo: Bruno"));
        assertTrue(get("/api/historico").body().contains("Bruno"));

        assertEquals(200, post("/api/historico/cancelar-ultimo", "").statusCode());
        assertTrue(get("/api/historico").body().equals("[]"));

        assertEquals(200, post("/api/desfazer", "").statusCode());
        assertTrue(get("/api/historico").body().contains("Bruno"));
    }

    @Test
    void filaVaziaEOperacoesSemEstadoRetornam404() throws Exception {
        assertEquals(404, post("/api/fila/chamar", "").statusCode());
        assertEquals(404, post("/api/historico/cancelar-ultimo", "").statusCode());
        assertEquals(404, post("/api/desfazer", "").statusCode());
        assertEquals(404, get("/rota-inexistente").statusCode());
    }

    @Test
    void metodoErradoRetorna405() throws Exception {
        assertEquals(405, post("/api/fila", "").statusCode());
        assertEquals(405, get("/api/fila/chamar").statusCode());
        assertEquals(405, post("/api/historico", "").statusCode());
    }
}
