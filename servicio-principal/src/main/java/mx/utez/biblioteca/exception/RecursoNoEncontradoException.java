package mx.utez.biblioteca.exception;

// Se lanza cuando un libro o autor no existe (se convierte en 404)
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
