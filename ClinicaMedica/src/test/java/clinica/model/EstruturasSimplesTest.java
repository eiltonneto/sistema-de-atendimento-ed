package clinica.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testes da pilha, da lista e do histórico. */
class EstruturasSimplesTest {

    private static Paciente paciente(int id) {
        return new Paciente("Paciente " + id, id, "Consulta", Prioridade.NORMAL);
    }

    // ---------- PilhaOperacoes ----------

    @Test
    void pilhaDesempilhaNaOrdemInversa() {
        PilhaOperacoes pilha = new PilhaOperacoes(1);
        Operacao a = new Operacao(TipoOperacoes.CADASTRAR, paciente(1));
        Operacao b = new Operacao(TipoOperacoes.ADICIONAR_FILA, paciente(1));
        Operacao c = new Operacao(TipoOperacoes.CHAMAR_PACIENTE, paciente(1));
        pilha.push(a);
        pilha.push(b); // força o redimensionamento (capacidade inicial 1)
        pilha.push(c);

        assertEquals(3, pilha.getTamanho());
        assertSame(c, pilha.topo());
        assertSame(c, pilha.pop());
        assertSame(b, pilha.pop());
        assertSame(a, pilha.pop());
        assertTrue(pilha.isVazia());
    }

    @Test
    void pilhaVaziaRetornaNull() {
        PilhaOperacoes pilha = new PilhaOperacoes(5);
        assertNull(pilha.pop());
        assertNull(pilha.topo());
        assertEquals(0, pilha.getTamanho());
    }

    // ---------- ListaPacientes ----------

    @Test
    void listaBuscaPorId() {
        ListaPacientes lista = new ListaPacientes(1);
        Paciente p2 = paciente(2);
        lista.adicionar(paciente(1));
        lista.adicionar(p2); // força o redimensionamento

        assertSame(p2, lista.buscarPorId(2));
        assertNull(lista.buscarPorId(99));
        assertEquals(2, lista.getTamanho());
    }

    @Test
    void listaRemovePorIdMantendoOrdemDosDemais() {
        ListaPacientes lista = new ListaPacientes(4);
        lista.adicionar(paciente(1));
        lista.adicionar(paciente(2));
        lista.adicionar(paciente(3));

        assertTrue(lista.removerPorId(2));
        assertFalse(lista.removerPorId(2));
        assertEquals(2, lista.getTamanho());
        assertEquals(1, lista.getPacientes()[0].getId());
        assertEquals(3, lista.getPacientes()[1].getId());
    }

    // ---------- HistoricoAtendimentos ----------

    @Test
    void historicoRemoveSempreOUltimoAtendido() {
        HistoricoAtendimentos historico = new HistoricoAtendimentos(1);
        historico.adicionar(paciente(1));
        historico.adicionar(paciente(2));

        assertEquals(2, historico.getUltimoAtendido().getId());
        assertEquals(2, historico.removerUltimo().getId());
        assertEquals(1, historico.removerUltimo().getId());
        assertNull(historico.removerUltimo());
        assertNull(historico.getUltimoAtendido());
        assertEquals(0, historico.getTamanho());
    }

    @Test
    void estruturasRejeitamCapacidadeInvalida() {
        assertThrows(IllegalArgumentException.class, () -> new PilhaOperacoes(0));
        assertThrows(IllegalArgumentException.class, () -> new ListaPacientes(-1));
        assertThrows(IllegalArgumentException.class, () -> new HistoricoAtendimentos(0));
    }
}
