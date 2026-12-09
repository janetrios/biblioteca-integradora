package mx.utez.bot;

import java.util.Scanner;

// Prueba los comandos en la terminal, sin Telegram. Usa los mismos archivos
// (token.txt, credenciales.txt, config.properties). Escribe "salir" para terminar.
public class ConsolaPrueba {

    public static void main(String[] args) throws Exception {
        Configuracion config = new Configuracion();
        ApiCliente api = new ApiCliente(config.getApiUrl(), config.getUsuario(), config.getPassword());
        ProcesadorComandos procesador = new ProcesadorComandos(api);

        System.out.println("Modo consola. Servicio: " + config.getApiUrl());
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("> ");
            if (!sc.hasNextLine()) {
                break;
            }
            String linea = sc.nextLine();
            if (linea.equalsIgnoreCase("salir")) {
                break;
            }
            System.out.println(procesador.procesar(1L, linea));
        }
    }
}
