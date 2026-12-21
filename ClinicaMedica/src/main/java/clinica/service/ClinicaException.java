package clinica.service;

/** Erro de regra de negócio da clínica. O tipo diz que categoria de problema ocorreu. */
public class ClinicaException extends RuntimeException {
    private static final long serialVersionUID = 1L;


    public enum Tipo {
        /** Dados inválidos enviados pelo usuário. */
        INVALIDO,
        /** Paciente ou operação inexistente. */
        NAO_ENCONTRADO,
        /** A ação conflita com o estado atual (ex.: paciente já está na fila). */
        CONFLITO
    }

    private final Tipo tipo;

    public ClinicaException(Tipo tipo, String mensagem) {
        super(mensagem);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }
}
