package clinica.model;

public class Paciente {
    public static final int NOME_MAX = 80;
    public static final int MOTIVO_MAX = 120;

    private final String nome;
    private final int id;
    private final String motivoConsulta;
    private final Prioridade prioridade;

    public Paciente(String nome, int id, String motivoConsulta, Prioridade prioridade) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }
        if (nome.trim().length() > NOME_MAX) {
            throw new IllegalArgumentException("Nome deve ter no máximo " + NOME_MAX + " caracteres.");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo.");
        }
        if (motivoConsulta == null || motivoConsulta.isBlank()) {
            throw new IllegalArgumentException("Motivo da consulta é obrigatório.");
        }
        if (motivoConsulta.trim().length() > MOTIVO_MAX) {
            throw new IllegalArgumentException("Motivo da consulta deve ter no máximo " + MOTIVO_MAX + " caracteres.");
        }
        if (prioridade == null) {
            throw new IllegalArgumentException("Prioridade é obrigatória.");
        }
        this.nome = nome.trim();
        this.id = id;
        this.motivoConsulta = motivoConsulta.trim();
        this.prioridade = prioridade;
    }

    public String getNome() {
        return nome;
    }

    public int getId() {
        return id;
    }

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    @Override
    public String toString() {
        return "Paciente{nome='" + nome + "', id=" + id
                + ", motivoConsulta='" + motivoConsulta + "', prioridade=" + prioridade + '}';
    }

    /** Uma linha de tabela para o terminal (colunas alinhadas com {@link #cabecalhoTabela()}). */
    public String exibirFormatado() {
        return String.format("| %-20s | %-6d | %-30s | %-11s |",
                cortar(nome, 20), id, cortar(motivoConsulta, 30), prioridade.getDescricao());
    }

    public static String cabecalhoTabela() {
        String linha = "+----------------------+--------+--------------------------------+-------------+";
        return linha + "\n| Nome                 | ID     | Motivo da consulta             | Prioridade  |\n" + linha;
    }

    public static String rodapeTabela() {
        return "+----------------------+--------+--------------------------------+-------------+";
    }

    private static String cortar(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }
}
