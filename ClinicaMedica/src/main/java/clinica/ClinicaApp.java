package clinica;

import clinica.service.ClinicaService;
import clinica.util.Menu;

public class ClinicaApp {
    public static void main(String[] args) {
        new Menu(new ClinicaService()).exibirMenu();
    }
}
