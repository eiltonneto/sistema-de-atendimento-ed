package clinica.model;

import java.util.Arrays;

/** Histórico de atendimentos com comportamento de pilha (o último atendido é o primeiro a sair). */
public class HistoricoAtendimentos {
    private Paciente[] atendimentos;
    private int tamanho;

    public HistoricoAtendimentos(int capacidadeInicial) {
        if (capacidadeInicial <= 0) {
            throw new IllegalArgumentException("Capacidade inicial deve ser maior que zero.");
        }
        this.atendimentos = new Paciente[capacidadeInicial];
        this.tamanho = 0;
    }

    public void adicionar(Paciente paciente) {
        if (tamanho == atendimentos.length) {
            atendimentos = Arrays.copyOf(atendimentos, atendimentos.length * 2);
        }
        atendimentos[tamanho++] = paciente;
    }

    /** Cópia dos atendimentos, do mais antigo para o mais recente. */
    public Paciente[] getAtendimentos() {
        return Arrays.copyOf(atendimentos, tamanho);
    }

    public int getTamanho() {
        return tamanho;
    }

    /** Último atendido sem remover, ou null se vazio. */
    public Paciente getUltimoAtendido() {
        return tamanho == 0 ? null : atendimentos[tamanho - 1];
    }

    /** Remove e retorna o último atendido, ou null se vazio. */
    public Paciente removerUltimo() {
        if (tamanho == 0) {
            return null;
        }
        Paciente ultimo = atendimentos[--tamanho];
        atendimentos[tamanho] = null;
        return ultimo;
    }
}
