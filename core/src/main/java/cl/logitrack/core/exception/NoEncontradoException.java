package cl.logitrack.core.exception;

/**
 * Se lanza cuando se referencia una entidad que no existe, por ejemplo una
 * ubicación inexistente al registrar un producto (RF-01) o un usuario/rol
 * que no está en la base de datos.
 */
public class NoEncontradoException extends RuntimeException {
    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
