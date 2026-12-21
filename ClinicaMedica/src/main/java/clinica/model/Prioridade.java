package clinica.model;

import java.text.Normalizer;

/**
 * Prioridade de atendimento. A ordem de declaração define a ordem de chamada:
 * quanto menor o ordinal(), mais urgente é o paciente.
 */
public enum Prioridade {
    EMERGENCIA("Emergência"),
    URGENCIA("Urgência"),
    NORMAL("Normal");

    private final String descricao;

    Prioridade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /**
     * Converte um texto digitado pelo usuário em Prioridade, ignorando
     * maiúsculas/minúsculas, espaços extras e acentos ("urgencia" == "Urgência").
     */
    public static Prioridade deTexto(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("Prioridade não informada. Use Emergência, Urgência ou Normal.");
        }
        String chave = semAcento(texto.trim()).toLowerCase();
        for (Prioridade p : values()) {
            if (semAcento(p.descricao).toLowerCase().equals(chave)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Prioridade inválida! Deve ser 'Emergência', 'Urgência' ou 'Normal'.");
    }

    private static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
