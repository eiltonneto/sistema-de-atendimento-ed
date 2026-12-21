package clinica;

import clinica.service.ClinicaService;
import clinica.util.Menu;
import clinica.web.ClinicaWebServer;

import java.io.IOException;

/**
 * Ponto de entrada.
 *
 *   java -jar clinica-medica-1.0.0.jar              -> menu no terminal
 *   java -jar clinica-medica-1.0.0.jar --web [porta] -> interface web (padrão: 8080)
 */
public class ClinicaApp {
    public static void main(String[] args) throws IOException {
        ClinicaService servico = new ClinicaService();

        if (args.length > 0 && args[0].equals("--web")) {
            int porta = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
            new ClinicaWebServer(servico, porta).iniciar();
            System.out.println("Interface web em http://localhost:" + porta + " (Ctrl+C para encerrar)");
        } else {
            new Menu(servico).exibirMenu();
        }
    }
}
