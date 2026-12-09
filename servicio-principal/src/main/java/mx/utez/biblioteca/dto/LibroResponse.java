package mx.utez.biblioteca.dto;

// Libro que se regresa en los GET. multaPorDia y multaTotal vienen del
// servicio auxiliar; si el auxiliar no responde quedan en null.
public record LibroResponse(
        Long id,
        String titulo,
        String isbn,
        String seccion,
        Integer diasAtraso,
        Long autorId,
        String autorNombre,
        Integer multaPorDia,
        Integer multaTotal
) {
}
