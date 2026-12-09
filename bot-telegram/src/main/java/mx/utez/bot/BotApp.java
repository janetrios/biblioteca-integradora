package mx.utez.bot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

// Punto de entrada: lee la configuracion y enciende el bot
public class BotApp {

    public static void main(String[] args) {
        try {
            Configuracion config = new Configuracion();
            ApiCliente api = new ApiCliente(config.getApiUrl(), config.getUsuario(), config.getPassword());
            ProcesadorComandos procesador = new ProcesadorComandos(api);

            TelegramBotsApi telegram = new TelegramBotsApi(DefaultBotSession.class);
            telegram.registerBot(new BibliotecaBot(config.getToken(), config.getBotUsername(), procesador));

            System.out.println("Bot encendido (@" + config.getBotUsername() + ")");
            System.out.println("Servicio principal: " + config.getApiUrl());
        } catch (Exception e) {
            System.err.println("No se pudo iniciar el bot: " + e.getMessage());
            System.exit(1);
        }
    }
}
