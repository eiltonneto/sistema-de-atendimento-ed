package clinica.web;

import clinica.model.Operacao;
import clinica.model.Paciente;
import clinica.service.ClinicaException;
import clinica.service.ClinicaService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Servidor HTTP e API REST da clínica, usando só o JDK (com.sun.net.httpserver).
 *
 * Rotas:
 *   GET  /                                   página (interface web)
 *   GET  /api/pacientes                      lista pacientes
 *   POST /api/pacientes                      cadastra {nome, id?, motivoConsulta, prioridade} -> 201
 *   GET  /api/pacientes/{id}                 busca um paciente
 *   GET  /api/fila                           fila de espera na ordem de chamada
 *   POST /api/fila/{id}                      coloca o paciente na fila
 *   POST /api/fila/chamar                    chama o próximo da fila
 *   GET  /api/historico                      pacientes já atendidos
 *   POST /api/historico/cancelar-ultimo      cancela o último atendimento
 *   POST /api/desfazer                       desfaz a última operação
 */
public class ClinicaWebServer {
    private static final int LIMITE_CORPO_BYTES = 10_000;

    private final ClinicaService servico;
    private final HttpServer servidor;

    /** Use porta 0 para o sistema escolher uma porta livre (útil em testes). */
    public ClinicaWebServer(ClinicaService servico, int porta) throws IOException {
        this.servico = servico;
        this.servidor = HttpServer.create(new InetSocketAddress(porta), 0);
        this.servidor.createContext("/", this::tratar);
        this.servidor.setExecutor(Executors.newFixedThreadPool(4));
    }

    public void iniciar() {
        servidor.start();
    }

    public void parar() {
        servidor.stop(0);
        ((java.util.concurrent.ExecutorService) servidor.getExecutor()).shutdown();
    }

    public int getPorta() {
        return servidor.getAddress().getPort();
    }

    private void tratar(HttpExchange ex) throws IOException {
        try {
            rotear(ex);
        } catch (ClinicaException e) {
            int status = switch (e.getTipo()) {
                case INVALIDO -> 400;
                case NAO_ENCONTRADO -> 404;
                case CONFLITO -> 409;
            };
            responder(ex, status, Json.erro(e.getMessage()));
        } catch (MetodoNaoPermitido e) {
            responder(ex, 405, Json.erro(e.getMessage()));
        } catch (IllegalArgumentException e) {
            responder(ex, 400, Json.erro(e.getMessage()));
        } catch (Exception e) {
            responder(ex, 500, Json.erro("Erro interno do servidor."));
        } finally {
            ex.close();
        }
    }

    private void rotear(HttpExchange ex) throws IOException {
        String metodo = ex.getRequestMethod();
        String caminho = ex.getRequestURI().getPath();
        if (caminho.length() > 1 && caminho.endsWith("/")) {
            caminho = caminho.substring(0, caminho.length() - 1);
        }

        if (caminho.equals("/") || caminho.equals("/index.html")) {
            exigirMetodo(metodo, "GET");
            paginaInicial(ex);
        } else if (caminho.equals("/api/pacientes")) {
            if (metodo.equals("GET")) {
                responder(ex, 200, Json.pacientes(servico.listarPacientes()));
            } else if (metodo.equals("POST")) {
                cadastrar(ex);
            } else {
                exigirMetodo(metodo, "GET, POST");
            }
        } else if (caminho.startsWith("/api/pacientes/")) {
            exigirMetodo(metodo, "GET");
            Paciente p = servico.buscarPaciente(lerId(caminho.substring("/api/pacientes/".length())));
            responder(ex, 200, Json.paciente(p));
        } else if (caminho.equals("/api/fila")) {
            exigirMetodo(metodo, "GET");
            responder(ex, 200, Json.pacientes(servico.listarFila()));
        } else if (caminho.equals("/api/fila/chamar")) {
            exigirMetodo(metodo, "POST");
            Paciente p = servico.chamarProximo();
            responder(ex, 200, Json.mensagem("Atendendo: " + p.getNome(), Json.paciente(p)));
        } else if (caminho.startsWith("/api/fila/")) {
            exigirMetodo(metodo, "POST");
            Paciente p = servico.adicionarNaFila(lerId(caminho.substring("/api/fila/".length())));
            responder(ex, 200, Json.mensagem("Paciente adicionado à fila.", Json.paciente(p)));
        } else if (caminho.equals("/api/historico")) {
            exigirMetodo(metodo, "GET");
            responder(ex, 200, Json.pacientes(servico.listarHistorico()));
        } else if (caminho.equals("/api/historico/cancelar-ultimo")) {
            exigirMetodo(metodo, "POST");
            Paciente p = servico.cancelarUltimoAtendimento();
            responder(ex, 200, Json.mensagem("Atendimento cancelado; paciente voltou para a fila.", Json.paciente(p)));
        } else if (caminho.equals("/api/desfazer")) {
            exigirMetodo(metodo, "POST");
            Operacao o = servico.desfazerUltimaOperacao();
            responder(ex, 200, Json.mensagem("Operação desfeita: " + o.getTipo(), Json.paciente(o.getPaciente())));
        } else {
            responder(ex, 404, Json.erro("Rota não encontrada: " + caminho));
        }
    }

    private void cadastrar(HttpExchange ex) throws IOException {
        Map<String, Object> corpo = Json.lerObjeto(lerCorpo(ex));
        Integer id = null;
        if (corpo.get("id") != null) {
            if (!(corpo.get("id") instanceof Integer)) {
                throw new IllegalArgumentException("O campo 'id' deve ser um número inteiro.");
            }
            id = (Integer) corpo.get("id");
        }
        Paciente p = servico.cadastrar(
                campoTexto(corpo, "nome"), id,
                campoTexto(corpo, "motivoConsulta"), campoTexto(corpo, "prioridade"));
        responder(ex, 201, Json.paciente(p));
    }

    private static String campoTexto(Map<String, Object> corpo, String campo) {
        Object valor = corpo.get(campo);
        if (valor != null && !(valor instanceof String)) {
            throw new IllegalArgumentException("O campo '" + campo + "' deve ser um texto.");
        }
        return (String) valor; // null é tratado como "não informado" pelas regras do serviço
    }

    private static int lerId(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID inválido: '" + texto + "'");
        }
    }

    private static String lerCorpo(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            byte[] bytes = in.readNBytes(LIMITE_CORPO_BYTES + 1);
            if (bytes.length > LIMITE_CORPO_BYTES) {
                throw new IllegalArgumentException("Corpo da requisição grande demais.");
            }
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private void paginaInicial(HttpExchange ex) throws IOException {
        try (InputStream in = ClinicaWebServer.class.getResourceAsStream("/web/index.html")) {
            if (in == null) {
                responder(ex, 404, Json.erro("Página não encontrada."));
                return;
            }
            enviar(ex, 200, "text/html; charset=utf-8", in.readAllBytes());
        }
    }

    /** Responde 405 (via exceção tratada) quando o método HTTP não é o esperado. */
    private static void exigirMetodo(String atual, String permitidos) {
        for (String m : permitidos.split(",\\s*")) {
            if (m.equals(atual)) {
                return;
            }
        }
        throw new MetodoNaoPermitido(permitidos);
    }

    private static final class MetodoNaoPermitido extends RuntimeException {
        private static final long serialVersionUID = 1L;

        MetodoNaoPermitido(String permitidos) {
            super("Método não permitido. Use: " + permitidos);
        }
    }

    private void responder(HttpExchange ex, int status, String json) throws IOException {
        enviar(ex, status, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private void enviar(HttpExchange ex, int status, String tipo, byte[] corpo) throws IOException {
        ex.getResponseHeaders().set("Content-Type", tipo);
        ex.sendResponseHeaders(status, corpo.length);
        ex.getResponseBody().write(corpo);
    }
}
