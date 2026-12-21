package clinica.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilaDeAtendimentoTest {
    private FilaDeAtendimento fila;

    @BeforeEach
    void criarFila() {
        fila = new FilaDeAtendimento(2);
    }

    private static Paciente paciente(int id, Prioridade prioridade) {
        return new Paciente("Paciente " + id, id, "Consulta", prioridade);
    }

    @Test
    void filaNovaEstaVazia() {
        assertTrue(fila.estaVazia());
        assertEquals(0, fila.getTamanho());
        assertNull(fila.chamarProximo());
    }

    @Test
    void mesmaPrioridadeSegueOrdemDeChegada() {
        fila.adicionar(paciente(1, Prioridade.NORMAL));
        fila.adicionar(paciente(2, Prioridade.NORMAL));
        fila.adicionar(paciente(3, Prioridade.NORMAL));

        assertEquals(1, fila.chamarProximo().getId());
        assertEquals(2, fila.chamarProximo().getId());
        assertEquals(3, fila.chamarProximo().getId());
    }

    @Test
    void prioridadeMaisUrgenteFuraAFila() {
        fila.adicionar(paciente(1, Prioridade.NORMAL));
        fila.adicionar(paciente(2, Prioridade.URGENCIA));
        fila.adicionar(paciente(3, Prioridade.EMERGENCIA));

        assertEquals(3, fila.chamarProximo().getId());
        assertEquals(2, fila.chamarProximo().getId());
        assertEquals(1, fila.chamarProximo().getId());
    }

    @Test
    void novoPacienteFicaDepoisDosDeMesmaPrioridade() {
        fila.adicionar(paciente(1, Prioridade.URGENCIA));
        fila.adicionar(paciente(2, Prioridade.NORMAL));
        fila.adicionar(paciente(3, Prioridade.URGENCIA));

        assertEquals(1, fila.getPacientes()[0].getId());
        assertEquals(3, fila.getPacientes()[1].getId());
        assertEquals(2, fila.getPacientes()[2].getId());
    }

    @Test
    void crescePassandoDaCapacidadeInicial() {
        for (int i = 1; i <= 10; i++) {
            fila.adicionar(paciente(i, Prioridade.NORMAL));
        }
        assertEquals(10, fila.getTamanho());
        assertEquals(1, fila.chamarProximo().getId());
    }

    @Test
    void adicionarNoInicioColocaPacienteNaFrenteMesmoComPrioridadeMenor() {
        fila.adicionar(paciente(1, Prioridade.EMERGENCIA));
        fila.adicionarNoInicio(paciente(2, Prioridade.NORMAL));

        assertEquals(2, fila.chamarProximo().getId());
        assertEquals(1, fila.chamarProximo().getId());
    }

    @Test
    void removerTiraPacienteDoMeioDaFila() {
        fila.adicionar(paciente(1, Prioridade.NORMAL));
        fila.adicionar(paciente(2, Prioridade.NORMAL));
        fila.adicionar(paciente(3, Prioridade.NORMAL));

        assertTrue(fila.remover(2));
        assertFalse(fila.contem(2));
        assertEquals(2, fila.getTamanho());
        assertEquals(1, fila.chamarProximo().getId());
        assertEquals(3, fila.chamarProximo().getId());
    }

    @Test
    void removerIdInexistenteRetornaFalse() {
        fila.adicionar(paciente(1, Prioridade.NORMAL));
        assertFalse(fila.remover(99));
        assertEquals(1, fila.getTamanho());
    }

    @Test
    void getPacientesRetornaCopiaEntaoAlterarNaoAfetaAFila() {
        fila.adicionar(paciente(1, Prioridade.NORMAL));
        Paciente[] copia = fila.getPacientes();
        copia[0] = null;
        assertEquals(1, fila.getPacientes()[0].getId());
    }

    @Test
    void capacidadeInicialInvalidaLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new FilaDeAtendimento(0));
    }
}
