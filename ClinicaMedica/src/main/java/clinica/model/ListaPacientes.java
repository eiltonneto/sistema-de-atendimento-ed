package clinica.model;

import java.util.Arrays;

/** TAD Lista implementado sobre array com redimensionamento dinâmico. */
public class ListaPacientes {
    private Paciente[] pacientes;
    private int tamanho;

    public ListaPacientes(int capacidadeInicial) {
        if (capacidadeInicial <= 0) {
            throw new IllegalArgumentException("Capacidade inicial deve ser maior que zero.");
        }
        this.pacientes = new Paciente[capacidadeInicial];
        this.tamanho = 0;
    }

    public void adicionar(Paciente paciente) {
        if (tamanho == pacientes.length) {
            pacientes = Arrays.copyOf(pacientes, pacientes.length * 2); // dobra a capacidade
        }
        pacientes[tamanho++] = paciente;
    }

    /** Busca linear pelo ID. Retorna null se não encontrar. */
    public Paciente buscarPorId(int id) {
        for (int i = 0; i < tamanho; i++) {
            if (pacientes[i].getId() == id) {
                return pacientes[i];
            }
        }
        return null;
    }

    /** Remove pelo ID deslocando os elementos seguintes. Retorna false se não existir. */
    public boolean removerPorId(int id) {
        for (int i = 0; i < tamanho; i++) {
            if (pacientes[i].getId() == id) {
                System.arraycopy(pacientes, i + 1, pacientes, i, tamanho - i - 1);
                pacientes[--tamanho] = null; // evita manter referência ao objeto removido
                return true;
            }
        }
        return false;
    }

    /** Cópia apenas com as posições válidas. */
    public Paciente[] getPacientes() {
        return Arrays.copyOf(pacientes, tamanho);
    }

    public int getTamanho() {
        return tamanho;
    }
}
