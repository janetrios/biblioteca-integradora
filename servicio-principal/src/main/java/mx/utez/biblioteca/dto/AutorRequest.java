package mx.utez.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que se reciben en POST /api/autores
public record AutorRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede pasar de 100 caracteres")
        String nombre,

        @NotBlank(message = "La nacionalidad es obligatoria")
        @Size(max = 60, message = "La nacionalidad no puede pasar de 60 caracteres")
        String nacionalidad
) {
}
