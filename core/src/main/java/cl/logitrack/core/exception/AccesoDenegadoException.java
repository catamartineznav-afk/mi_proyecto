package cl.logitrack.core.exception;

/**
 * Se lanza cuando un usuario intenta ejecutar una acción para la que su rol
 * no tiene permisos. Corresponde a "permisos insuficientes" (RF-02).
 */
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
