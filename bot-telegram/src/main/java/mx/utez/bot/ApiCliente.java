package mx.utez.bot;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

// Cliente HTTP hacia el servicio principal.
// GET sin autenticacion; POST con Basic Auth (credenciales.txt).
public class ApiCliente {

    // Respuesta simple: codigo de estado y cuerpo
    public record Respuesta(int status, String cuerpo) {
    }

    private final HttpClient http;
    private final String baseUrl;
    private final String authHeader;

    public ApiCliente(String baseUrl, String usuario, String password) {
        this.baseUrl = baseUrl;
        String par = usuario + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(par.getBytes(StandardCharsets.UTF_8));
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    // Lanza IOException si no hay conexion con el servicio
    public Respuesta get(String ruta) throws IOException {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + ruta))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .GET()
                .build();
        return enviar(peticion);
    }

    public Respuesta post(String ruta, String json) throws IOException {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + ruta))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", authHeader)
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        return enviar(peticion);
    }

    private Respuesta enviar(HttpRequest peticion) throws IOException {
        try {
            HttpResponse<String> r = http.send(peticion,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return new Respuesta(r.statusCode(), r.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Peticion interrumpida", e);
        }
    }
}
