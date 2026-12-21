package clinica.util;

import clinica.model.Operacao;
import clinica.model.Paciente;
import clinica.service.ClinicaException;
import clinica.service.ClinicaService;

import java.util.NoSuchElementException;
import java.util.Scanner;

/** Interface de terminal. Só lê/mostra dados; as regras ficam no {@link ClinicaService}. */
public class Menu {
    private final ClinicaService servico;
    private final Scanner scanner;

    public Menu(ClinicaService servico) {
        this.servico = servico;
        this.scanner = new Scanner(System.in);
    }

    public void exibirMenu() {
        int opcao;
        do {
            System.out.println("\n======== Sistema de Clínica Médica =======");
            System.out.println("1. Cadastrar Paciente");
            System.out.println("2. Adicionar Paciente à Fila de Atendimento");
            System.out.println("3. Chamar Próximo Paciente");
            System.out.println("4. Ver Fila de Espera");
            System.out.println("5. Ver Histórico de Atendimentos");
            System.out.println("6. Desfazer Última Operação");
            System.out.println("7. Cancelar Último Atendimento");
            System.out.println("0. Sair");
            opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrarPaciente();
                    case 2 -> adicionarPacienteAFila();
                    case 3 -> chamarProximoPaciente();
                    case 4 -> imprimirTabela("Fila de Espera", servico.listarFila());
                    case 5 -> imprimirTabela("Histórico de Atendimentos", servico.listarHistorico());
                    case 6 -> desfazerUltimaOperacao();
                    case 7 -> cancelarAtendimento();
                    case 0 -> System.out.println("Saindo...");
                    default -> System.out.println("Opção inválida!");
                }
            } catch (ClinicaException e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (NoSuchElementException e) {
                // Scanner sem mais entrada (ex.: Ctrl+D ou entrada redirecionada acabou).
                System.out.println("\nEntrada encerrada. Saindo...");
                return;
            }
        } while (opcao != 0);
    }

    private int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida! Digite um número inteiro.");
            }
        }
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private void cadastrarPaciente() {
        String nome = lerTexto("Nome do paciente: ");
        int id = lerInteiro("ID do paciente: ");
        String motivo = lerTexto("Motivo da consulta: ");
        String prioridade = lerTexto("Prioridade [Emergência, Urgência, Normal]: ");
        servico.cadastrar(nome, id, motivo, prioridade);
        System.out.println("Paciente cadastrado com sucesso!");
    }

    private void adicionarPacienteAFila() {
        int id = lerInteiro("ID do paciente: ");
        servico.adicionarNaFila(id);
        System.out.println("Paciente adicionado à fila de atendimento!");
    }

    private void chamarProximoPaciente() {
        Paciente paciente = servico.chamarProximo();
        System.out.println("Atendendo: " + paciente.getNome());
    }

    private void cancelarAtendimento() {
        Paciente ultimo = servico.ultimoAtendido();
        if (ultimo == null) {
            System.out.println("Nenhum paciente foi atendido ainda!");
            return;
        }
        System.out.println("\nÚltimo atendido:\n" + Paciente.cabecalhoTabela());
        System.out.println(ultimo.exibirFormatado());
        System.out.println(Paciente.rodapeTabela());

        String confirmacao;
        do {
            confirmacao = lerTexto("Confirmar cancelamento? (Sim/Não): ");
        } while (!confirmacao.equalsIgnoreCase("sim") && !confirmacao.equalsIgnoreCase("não")
                && !confirmacao.equalsIgnoreCase("nao"));

        if (confirmacao.equalsIgnoreCase("sim")) {
            Paciente cancelado = servico.cancelarUltimoAtendimento();
            System.out.println("Atendimento cancelado: " + cancelado.getNome() + " voltou para a fila.");
        } else {
            System.out.println("Cancelamento não confirmado. Operação abortada.");
        }
    }

    private void desfazerUltimaOperacao() {
        Operacao desfeita = servico.desfazerUltimaOperacao();
        System.out.println("Operação desfeita: " + desfeita.getTipo() + " (" + desfeita.getPaciente().getNome() + ")");
    }

    private void imprimirTabela(String titulo, Paciente[] pacientes) {
        System.out.println("\n========== " + titulo + " ==========");
        if (pacientes.length == 0) {
            System.out.println("(vazio)");
            return;
        }
        System.out.println(Paciente.cabecalhoTabela());
        for (Paciente p : pacientes) {
            System.out.println(p.exibirFormatado());
        }
        System.out.println(Paciente.rodapeTabela());
    }
}
