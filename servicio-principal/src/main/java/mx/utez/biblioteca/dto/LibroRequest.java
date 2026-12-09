package mx.utez.biblioteca.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Datos que se reciben en POST /api/libros
public record LibroRequest(

        @NotBlank(message = "El titulo es obligatorio")
        @Size(max = 150, message = "El titulo no puede pasar de 150 caracteres")
        String titulo,

        @NotBlank(message = "El ISBN es obligatorio")
        @Size(max = 20, message = "El ISBN no puede pasar de 20 caracteres")
        String isbn,

        @NotBlank(message = "La seccion es obligatoria")
        String seccion,

        // Opcional: si no se manda, se guarda en 0
        @Min(value = 0, message = "Los dias de atraso no pueden ser negativos")
        Integer diasAtraso,

        @NotNull(message = "El autorId es obligatorio")
        Long autorId
) {
}
