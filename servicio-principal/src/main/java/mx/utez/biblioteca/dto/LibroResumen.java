package mx.utez.biblioteca.dto;

// Version corta del libro para mostrarlo dentro de un autor
public record LibroResumen(
        Long id,
        String titulo,
        String isbn,
        String seccion
) {
}
