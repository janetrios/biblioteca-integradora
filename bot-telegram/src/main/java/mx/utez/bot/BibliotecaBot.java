package mx.utez.bot;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

// Conexion con Telegram: recibe mensajes y manda la respuesta
public class BibliotecaBot extends TelegramLongPollingBot {

    // Telegram no acepta mensajes de mas de 4096 caracteres
    private static final int MAX_MENSAJE = 4000;

    private final String username;
    private final ProcesadorComandos procesador;

    public BibliotecaBot(String token, String username, ProcesadorComandos procesador) {
        super(token);
        this.username = username;
        this.procesador = procesador;
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        long chatId = update.getMessage().getChatId();
        String texto = update.getMessage().getText();

        String respuesta;
        try {
            respuesta = procesador.procesar(chatId, texto);
        } catch (Exception e) {
            respuesta = "Ocurrio un error, intenta de nuevo.";
        }
        enviar(chatId, respuesta);
    }

    private void enviar(long chatId, String texto) {
        // Si el texto es muy largo se manda en varias partes
        for (int i = 0; i < texto.length(); i += MAX_MENSAJE) {
            String parte = texto.substring(i, Math.min(texto.length(), i + MAX_MENSAJE));
            try {
                execute(new SendMessage(String.valueOf(chatId), parte));
            } catch (TelegramApiException e) {
                System.err.println("No se pudo enviar el mensaje: " + e.getMessage());
            }
        }
    }
}
