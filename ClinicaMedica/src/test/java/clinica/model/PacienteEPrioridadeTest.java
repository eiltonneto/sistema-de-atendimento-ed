package clinica.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PacienteEPrioridadeTest {

    @Test
    void prioridadeIgnoraAcentoCaixaEEspacos() {
        assertEquals(Prioridade.URGENCIA, Prioridade.deTexto("urgencia"));
        assertEquals(Prioridade.URGENCIA, Prioridade.deTexto("  URGÊNCIA "));
        assertEquals(Prioridade.EMERGENCIA, Prioridade.deTexto("Emergência"));
        assertEquals(Prioridade.NORMAL, Prioridade.deTexto("normal"));
    }

    @Test
    void prioridadeInvalidaOuNulaLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> Prioridade.deTexto("Roxa"));
        assertThrows(IllegalArgumentException.class, () -> Prioridade.deTexto(null));
    }

    @Test
    void emergenciaVemAntesDeUrgenciaEDeNormal() {
        assertTrue(Prioridade.EMERGENCIA.compareTo(Prioridade.URGENCIA) < 0);
        assertTrue(Prioridade.URGENCIA.compareTo(Prioridade.NORMAL) < 0);
    }

    @Test
    void pacienteValidoGuardaOsDadosSemEspacosExtras() {
        Paciente p = new Paciente("  Ana  ", 1, " Dor de cabeça ", Prioridade.NORMAL);
        assertEquals("Ana", p.getNome());
        assertEquals("Dor de cabeça", p.getMotivoConsulta());
        assertEquals(1, p.getId());
    }

    @Test
    void pacienteRejeitaNomeEMotivoMaioresQueOLimite() {
        String nomeGrande = "a".repeat(Paciente.NOME_MAX + 1);
        String motivoGrande = "b".repeat(Paciente.MOTIVO_MAX + 1);
        assertThrows(IllegalArgumentException.class, () -> new Paciente(nomeGrande, 1, "x", Prioridade.NORMAL));
        assertThrows(IllegalArgumentException.class, () -> new Paciente("Ana", 1, motivoGrande, Prioridade.NORMAL));
        // exatamente no limite é aceito
        assertEquals(Paciente.NOME_MAX,
                new Paciente("a".repeat(Paciente.NOME_MAX), 1, "x", Prioridade.NORMAL).getNome().length());
    }

    @Test
    void pacienteComDadosInvalidosLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new Paciente(" ", 1, "x", Prioridade.NORMAL));
        assertThrows(IllegalArgumentException.class, () -> new Paciente(null, 1, "x", Prioridade.NORMAL));
        assertThrows(IllegalArgumentException.class, () -> new Paciente("Ana", 0, "x", Prioridade.NORMAL));
        assertThrows(IllegalArgumentException.class, () -> new Paciente("Ana", 1, "", Prioridade.NORMAL));
        assertThrows(IllegalArgumentException.class, () -> new Paciente("Ana", 1, "x", null));
    }
}
