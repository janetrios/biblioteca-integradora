package mx.utez.biblioteca.dto;

import java.util.List;

// Autor con sus libros (sin ciclos: los libros no traen al autor de regreso)
public record AutorResponse(
        Long id,
        String nombre,
        String nacionalidad,
        List<LibroResumen> libros
) {
}
