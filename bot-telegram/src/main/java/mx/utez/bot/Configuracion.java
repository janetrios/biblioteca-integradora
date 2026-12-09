package mx.utez.bot;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

// Lee los archivos de configuracion del bot:
//   token.txt         -> token de Telegram (secreto)
//   credenciales.txt  -> usuario:contrasena del Basic Auth (secreto)
//   config.properties -> URL del servicio principal y username del bot
// Los busca en la carpeta actual o dentro de bot-telegram/
// (por si se corre desde la raiz del repositorio).
public class Configuracion {

    private final String token;
    private final String usuario;
    private final String password;
    private final String apiUrl;
    private final String botUsername;

    public Configuracion() throws IOException {
        this.token = leerTexto("token.txt");

        String credenciales = leerTexto("credenciales.txt");
        int separador = credenciales.indexOf(':');
        if (separador <= 0) {
            throw new IOException("credenciales.txt debe tener el formato usuario:contrasena");
        }
        this.usuario = credenciales.substring(0, separador).trim();
        this.password = credenciales.substring(separador + 1).trim();

        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(buscar("config.properties"), StandardCharsets.UTF_8)) {
            props.load(reader);
        }

        // La variable de entorno API_URL tiene prioridad sobre el archivo
        String url = System.getenv("API_URL");
        if (url == null || url.isBlank()) {
            url = props.getProperty("api.url", "http://localhost:8080");
        }
        this.apiUrl = url.trim().replaceAll("/+$", "");
        this.botUsername = props.getProperty("bot.username", "").trim();
    }

    private static String leerTexto(String nombre) throws IOException {
        String contenido = Files.readString(buscar(nombre), StandardCharsets.UTF_8).trim();
        if (contenido.isEmpty()) {
            throw new IOException("El archivo " + nombre + " esta vacio");
        }
        return contenido;
    }

    private static Path buscar(String nombre) throws IOException {
        Path[] opciones = {Path.of(nombre), Path.of("bot-telegram", nombre)};
        for (Path p : opciones) {
            if (Files.exists(p)) {
                return p;
            }
        }
        throw new IOException("No se encontro " + nombre
                + ". Debe estar en la carpeta bot-telegram (junto al pom.xml).");
    }

    public String getToken() {
        return token;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getPassword() {
        return password;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public String getBotUsername() {
        return botUsername;
    }
}
