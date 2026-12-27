package cl.logitrack.core.exception;

/**
 * Se lanza cuando los datos de entrada no cumplen las reglas de validación
 * (campos incompletos, valores fuera de rango o formatos inválidos).
 * Corresponde a las excepciones "campos incompletos" y "datos inválidos"
 * de los requerimientos RF-01 y RF-02.
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String mensaje) {
        super(mensaje);
    }
}
