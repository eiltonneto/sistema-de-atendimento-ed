package clinica.model;

import java.util.Arrays;

/**
 * Fila de atendimento com prioridade, implementada sobre array.
 *
 * Regra: Emergência antes de Urgência antes de Normal; dentro da mesma
 * prioridade vale a ordem de chegada (FIFO). O array fica sempre ordenado,
 * então o próximo a ser chamado é sempre o da posição 0.
 */
public class FilaDeAtendimento {
    private Paciente[] fila;
    private int tamanho;

    public FilaDeAtendimento(int capacidadeInicial) {
        if (capacidadeInicial <= 0) {
            throw new IllegalArgumentException("Capacidade inicial deve ser maior que zero.");
        }
        this.fila = new Paciente[capacidadeInicial];
        this.tamanho = 0;
    }

    /** Insere respeitando a prioridade (inserção ordenada, estável). */
    public void adicionar(Paciente paciente) {
        garantirCapacidade();
        int posicao = tamanho;
        // anda para trás enquanto o anterior for MENOS urgente que o novo
        while (posicao > 0 && fila[posicao - 1].getPrioridade().compareTo(paciente.getPrioridade()) > 0) {
            fila[posicao] = fila[posicao - 1];
            posicao--;
        }
        fila[posicao] = paciente;
        tamanho++;
    }

    /** Usado para desfazer uma chamada: o paciente volta para o início da fila. */
    public void adicionarNoInicio(Paciente paciente) {
        garantirCapacidade();
        System.arraycopy(fila, 0, fila, 1, tamanho);
        fila[0] = paciente;
        tamanho++;
    }

    /** Remove e retorna o primeiro da fila, ou null se estiver vazia. */
    public Paciente chamarProximo() {
        if (tamanho == 0) {
            return null;
        }
        Paciente proximo = fila[0];
        System.arraycopy(fila, 1, fila, 0, tamanho - 1);
        fila[--tamanho] = null;
        return proximo;
    }

    public boolean contem(int id) {
        for (int i = 0; i < tamanho; i++) {
            if (fila[i].getId() == id) {
                return true;
            }
        }
        return false;
    }

    /** Remove o paciente com o ID informado. Retorna false se ele não estava na fila. */
    public boolean remover(int id) {
        for (int i = 0; i < tamanho; i++) {
            if (fila[i].getId() == id) {
                System.arraycopy(fila, i + 1, fila, i, tamanho - i - 1);
                fila[--tamanho] = null;
                return true;
            }
        }
        return false;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public int getTamanho() {
        return tamanho;
    }

    /** Cópia da fila na ordem de chamada. */
    public Paciente[] getPacientes() {
        return Arrays.copyOf(fila, tamanho);
    }

    private void garantirCapacidade() {
        if (tamanho == fila.length) {
            fila = Arrays.copyOf(fila, fila.length * 2);
        }
    }
}
