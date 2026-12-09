package mx.utez.biblioteca.exception;

// Se lanza cuando los datos no cumplen una regla de negocio (se convierte en 400)
public class DatosInvalidosException extends RuntimeException {

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
