package mx.utez.biblioteca.client;

import mx.utez.biblioteca.dto.MultaInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

// Cliente HTTP hacia el servicio auxiliar de multas.
// Nunca lanza excepciones: si el auxiliar falla, regresa null.
@Component
public class MultaClient {

    private static final Logger log = LoggerFactory.getLogger(MultaClient.class);

    private final RestTemplate restTemplate;
    private final String auxiliarUrl;

    public MultaClient(@Value("${auxiliar.url}") String auxiliarUrl,
                       @Value("${auxiliar.connect-timeout}") int connectTimeout,
                       @Value("${auxiliar.read-timeout}") int readTimeout) {
        // Quita la "/" final por si la URL se puso asi en la variable
        this.auxiliarUrl = auxiliarUrl.endsWith("/")
                ? auxiliarUrl.substring(0, auxiliarUrl.length() - 1)
                : auxiliarUrl;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        this.restTemplate = new RestTemplate(factory);
    }

    public MultaInfo consultarMulta(String seccion, Integer diasAtraso) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(auxiliarUrl)
                    .path("/api/multa")
                    .queryParam("seccion", seccion)
                    .queryParam("diasAtraso", diasAtraso == null ? 0 : diasAtraso)
                    .encode()
                    .build()
                    .toUri();
            return restTemplate.getForObject(uri, MultaInfo.class);
        } catch (Exception e) {
            // Caido, timeout, 4xx/5xx o URL mal escrita: no se rompe nada
            log.warn("No se pudo obtener la multa del servicio auxiliar: {}", e.getMessage());
            return null;
        }
    }
}
