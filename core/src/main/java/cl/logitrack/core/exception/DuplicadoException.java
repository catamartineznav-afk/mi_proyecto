package cl.logitrack.core.exception;

/**
 * Se lanza cuando se intenta registrar un identificador único que ya existe
 * (SKU de producto duplicado, código de ubicación o username de usuario).
 * Corresponde a "identificador duplicado" (RF-01) y "usuario duplicado" (RF-02).
 */
public class DuplicadoException extends RuntimeException {
    public DuplicadoException(String mensaje) {
        super(mensaje);
    }
}
