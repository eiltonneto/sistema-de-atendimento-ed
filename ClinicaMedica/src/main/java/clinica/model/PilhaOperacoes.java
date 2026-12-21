package clinica.model;

import java.util.Arrays;

/** TAD Pilha (LIFO) de operações, usada para desfazer a última ação. */
public class PilhaOperacoes {
    private Operacao[] operacoes;
    private int topo;

    public PilhaOperacoes(int capacidadeInicial) {
        if (capacidadeInicial <= 0) {
            throw new IllegalArgumentException("Capacidade inicial deve ser maior que zero.");
        }
        this.operacoes = new Operacao[capacidadeInicial];
        this.topo = -1;
    }

    public void push(Operacao operacao) {
        if (topo == operacoes.length - 1) {
            operacoes = Arrays.copyOf(operacoes, operacoes.length * 2);
        }
        operacoes[++topo] = operacao;
    }

    /** Remove e retorna o topo, ou null se a pilha estiver vazia. */
    public Operacao pop() {
        if (topo == -1) {
            return null;
        }
        Operacao operacao = operacoes[topo];
        operacoes[topo--] = null;
        return operacao;
    }

    /** Consulta o topo sem remover, ou null se vazia. */
    public Operacao topo() {
        return topo == -1 ? null : operacoes[topo];
    }

    public boolean isVazia() {
        return topo == -1;
    }

    public int getTamanho() {
        return topo + 1;
    }
}
