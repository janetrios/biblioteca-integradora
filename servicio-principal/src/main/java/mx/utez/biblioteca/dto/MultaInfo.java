package mx.utez.biblioteca.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Lo que responde el servicio auxiliar en GET /api/multa
@JsonIgnoreProperties(ignoreUnknown = true)
public record MultaInfo(
        String seccion,
        Integer diasAtraso,
        Integer multaPorDia,
        Integer multaTotal
) {
}
