package clinica.service;

import clinica.model.Operacao;
import clinica.model.Paciente;
import clinica.model.TipoOperacoes;
import clinica.service.ClinicaException.Tipo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClinicaServiceTest {
    private ClinicaService servico;

    @BeforeEach
    void criarServico() {
        servico = new ClinicaService();
    }

    private Tipo tipoDoErro(Runnable acao) {
        return assertThrows(ClinicaException.class, acao::run).getTipo();
    }

    @Test
    void cadastrarSemIdGeraIdsSequenciais() {
        Paciente a = servico.cadastrar("Ana", null, "Dor", "Normal");
        Paciente b = servico.cadastrar("Bia", null, "Febre", "Urgência");
        assertEquals(1, a.getId());
        assertEquals(2, b.getId());
    }

    @Test
    void idGeradoPulaIdsJaUsadosManualmente() {
        servico.cadastrar("Ana", 1, "Dor", "Normal");
        Paciente b = servico.cadastrar("Bia", null, "Febre", "Normal");
        assertEquals(2, b.getId());
    }

    @Test
    void cadastrarComDadosInvalidosLancaInvalido() {
        assertEquals(Tipo.INVALIDO, tipoDoErro(() -> servico.cadastrar("", null, "Dor", "Normal")));
        assertEquals(Tipo.INVALIDO, tipoDoErro(() -> servico.cadastrar("Ana", null, "Dor", "Roxa")));
        assertEquals(Tipo.INVALIDO, tipoDoErro(() -> servico.cadastrar("Ana", -5, "Dor", "Normal")));
    }

    @Test
    void cadastrarComTextoMuitoLongoLancaInvalido() {
        String longo = "x".repeat(500);
        assertEquals(Tipo.INVALIDO, tipoDoErro(() -> servico.cadastrar(longo, null, "Dor", "Normal")));
        assertEquals(Tipo.INVALIDO, tipoDoErro(() -> servico.cadastrar("Ana", null, longo, "Normal")));
        assertEquals(0, servico.listarPacientes().length);
    }

    @Test
    void cadastrarIdRepetidoLancaConflito() {
        servico.cadastrar("Ana", 7, "Dor", "Normal");
        assertEquals(Tipo.CONFLITO, tipoDoErro(() -> servico.cadastrar("Bia", 7, "Febre", "Normal")));
    }

    @Test
    void naoPermiteColocarNaFilaDuasVezesNemPacienteInexistente() {
        servico.cadastrar("Ana", 1, "Dor", "Normal");
        servico.adicionarNaFila(1);
        assertEquals(Tipo.CONFLITO, tipoDoErro(() -> servico.adicionarNaFila(1)));
        assertEquals(Tipo.NAO_ENCONTRADO, tipoDoErro(() -> servico.adicionarNaFila(99)));
    }

    @Test
    void chamarProximoRespeitaPrioridadeEMoveParaOHistorico() {
        servico.cadastrar("Ana", 1, "Dor", "Normal");
        servico.cadastrar("Bia", 2, "Parada", "Emergência");
        servico.adicionarNaFila(1);
        servico.adicionarNaFila(2);

        assertEquals("Bia", servico.chamarProximo().getNome());
        assertEquals(1, servico.listarFila().length);
        assertEquals(1, servico.listarHistorico().length);
        assertEquals("Bia", servico.ultimoAtendido().getNome());
    }

    @Test
    void chamarComFilaVaziaLancaNaoEncontrado() {
        assertEquals(Tipo.NAO_ENCONTRADO, tipoDoErro(() -> servico.chamarProximo()));
    }

    @Test
    void cancelarUltimoAtendimentoDevolvePacienteParaAFila() {
        servico.cadastrar("Ana", 1, "Dor", "Normal");
        servico.adicionarNaFila(1);
        servico.chamarProximo();

        Paciente cancelado = servico.cancelarUltimoAtendimento();

        assertEquals("Ana", cancelado.getNome());
        assertEquals(0, servico.listarHistorico().length);
        assertEquals(1, servico.listarFila().length);
    }

    @Test
    void cancelarSemAtendimentosLancaNaoEncontrado() {
        assertEquals(Tipo.NAO_ENCONTRADO, tipoDoErro(() -> servico.cancelarUltimoAtendimento()));
    }

    @Test
    void desfazerSemOperacoesLancaNaoEncontrado() {
        assertEquals(Tipo.NAO_ENCONTRADO, tipoDoErro(() -> servico.desfazerUltimaOperacao()));
    }

    @Test
    void desfazerCadastroRemovePaciente() {
        servico.cadastrar("Ana", 1, "Dor", "Normal");
        Operacao desfeita = servico.desfazerUltimaOperacao();

        assertEquals(TipoOperacoes.CADASTRAR, desfeita.getTipo());
        assertEquals(0, servico.listarPacientes().length);
    }

    @Test
    void desfazerAdicaoNaFilaTiraPacienteDaFila() {
        servico.cadastrar("Ana", 1, "Dor", "Normal");
        servico.adicionarNaFila(1);
        servico.desfazerUltimaOperacao();

        assertEquals(0, servico.listarFila().length);
        assertEquals(1, servico.listarPacientes().length);
    }

    @Test
    void desfazerChamadaDevolvePacienteParaOInicioDaFila() {
        servico.cadastrar("Ana", 1, "Dor", "Normal");
        servico.cadastrar("Bia", 2, "Parada", "Emergência");
        servico.adicionarNaFila(1);
        servico.adicionarNaFila(2);
        servico.chamarProximo(); // Bia

        servico.desfazerUltimaOperacao();

        assertEquals(0, servico.listarHistorico().length);
        assertEquals("Bia", servico.listarFila()[0].getNome());
        assertEquals("Ana", servico.listarFila()[1].getNome());
    }

    @Test
    void desfazerCancelamentoVoltaPacienteParaOHistorico() {
        servico.cadastrar("Ana", 1, "Dor", "Normal");
        servico.adicionarNaFila(1);
        servico.chamarProximo();
        servico.cancelarUltimoAtendimento();

        servico.desfazerUltimaOperacao();

        assertEquals(0, servico.listarFila().length);
        assertEquals("Ana", servico.ultimoAtendido().getNome());
    }

    @Test
    void desfazerVariasVezesVoltaAoEstadoInicial() {
        servico.cadastrar("Ana", 1, "Dor", "Normal");
        servico.adicionarNaFila(1);
        servico.chamarProximo();
        servico.cancelarUltimoAtendimento();

        for (int i = 0; i < 4; i++) {
            servico.desfazerUltimaOperacao();
        }

        assertEquals(0, servico.listarPacientes().length);
        assertEquals(0, servico.listarFila().length);
        assertNull(servico.ultimoAtendido());
        assertEquals(Tipo.NAO_ENCONTRADO, tipoDoErro(() -> servico.desfazerUltimaOperacao()));
    }
}
