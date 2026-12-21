package clinica.service;

import clinica.model.FilaDeAtendimento;
import clinica.model.HistoricoAtendimentos;
import clinica.model.ListaPacientes;
import clinica.model.Operacao;
import clinica.model.Paciente;
import clinica.model.PilhaOperacoes;
import clinica.model.Prioridade;
import clinica.model.TipoOperacoes;
import clinica.service.ClinicaException.Tipo;

/**
 * Regras de negócio da clínica. Tanto o menu de terminal quanto a interface web
 * usam esta classe, então a lógica existe em um único lugar e nenhuma classe do
 * modelo precisa imprimir nada.
 *
 * Os métodos são synchronized porque o servidor web atende várias requisições
 * ao mesmo tempo e as estruturas de dados (arrays) não são thread-safe.
 */
public class ClinicaService {
    private final ListaPacientes pacientes = new ListaPacientes(100);
    private final FilaDeAtendimento fila = new FilaDeAtendimento(10);
    private final HistoricoAtendimentos historico = new HistoricoAtendimentos(100);
    private final PilhaOperacoes operacoes = new PilhaOperacoes(50);
    private int proximoId = 1;

    /**
     * Cadastra um paciente. Se {@code id} for null, gera o próximo ID livre.
     */
    public synchronized Paciente cadastrar(String nome, Integer id, String motivo, String prioridadeTexto) {
        Paciente paciente;
        try {
            int idFinal = (id != null) ? id : proximoIdLivre();
            if (pacientes.buscarPorId(idFinal) != null) {
                throw new ClinicaException(Tipo.CONFLITO, "ID já existente: " + idFinal);
            }
            paciente = new Paciente(nome, idFinal, motivo, Prioridade.deTexto(prioridadeTexto));
        } catch (IllegalArgumentException e) {
            throw new ClinicaException(Tipo.INVALIDO, e.getMessage());
        }
        pacientes.adicionar(paciente);
        operacoes.push(new Operacao(TipoOperacoes.CADASTRAR, paciente));
        return paciente;
    }

    public synchronized Paciente adicionarNaFila(int id) {
        Paciente paciente = buscarObrigatorio(id);
        if (fila.contem(id)) {
            throw new ClinicaException(Tipo.CONFLITO, "Paciente já está na fila: " + paciente.getNome());
        }
        fila.adicionar(paciente);
        operacoes.push(new Operacao(TipoOperacoes.ADICIONAR_FILA, paciente));
        return paciente;
    }

    public synchronized Paciente chamarProximo() {
        Paciente paciente = fila.chamarProximo();
        if (paciente == null) {
            throw new ClinicaException(Tipo.NAO_ENCONTRADO, "Nenhum paciente na fila de espera.");
        }
        historico.adicionar(paciente);
        operacoes.push(new Operacao(TipoOperacoes.CHAMAR_PACIENTE, paciente));
        return paciente;
    }

    /** Cancela o último atendimento: o paciente sai do histórico e volta para a fila. */
    public synchronized Paciente cancelarUltimoAtendimento() {
        Paciente paciente = historico.removerUltimo();
        if (paciente == null) {
            throw new ClinicaException(Tipo.NAO_ENCONTRADO, "Nenhum paciente foi atendido ainda.");
        }
        fila.adicionar(paciente);
        operacoes.push(new Operacao(TipoOperacoes.CANCELAR_ATENDIMENTO, paciente));
        return paciente;
    }

    /** Desfaz a última operação registrada na pilha e devolve qual foi desfeita. */
    public synchronized Operacao desfazerUltimaOperacao() {
        Operacao operacao = operacoes.pop();
        if (operacao == null) {
            throw new ClinicaException(Tipo.NAO_ENCONTRADO, "Nenhuma operação para desfazer.");
        }
        Paciente paciente = operacao.getPaciente();
        switch (operacao.getTipo()) {
            case CADASTRAR -> pacientes.removerPorId(paciente.getId());
            case ADICIONAR_FILA -> fila.remover(paciente.getId());
            case CHAMAR_PACIENTE -> {
                historico.removerUltimo();
                fila.adicionarNoInicio(paciente); // ele era o primeiro da fila quando foi chamado
            }
            case CANCELAR_ATENDIMENTO -> {
                fila.remover(paciente.getId());
                historico.adicionar(paciente);
            }
        }
        return operacao;
    }

    public synchronized Paciente buscarPaciente(int id) {
        return buscarObrigatorio(id);
    }

    public synchronized Paciente[] listarPacientes() {
        return pacientes.getPacientes();
    }

    public synchronized Paciente[] listarFila() {
        return fila.getPacientes();
    }

    public synchronized Paciente[] listarHistorico() {
        return historico.getAtendimentos();
    }

    public synchronized Paciente ultimoAtendido() {
        return historico.getUltimoAtendido();
    }

    private Paciente buscarObrigatorio(int id) {
        Paciente paciente = pacientes.buscarPorId(id);
        if (paciente == null) {
            throw new ClinicaException(Tipo.NAO_ENCONTRADO, "Paciente não encontrado: " + id);
        }
        return paciente;
    }

    private int proximoIdLivre() {
        while (pacientes.buscarPorId(proximoId) != null) {
            proximoId++;
        }
        return proximoId++;
    }
}
