package cl.logitrack.inventario.validation;

/**
 * Excepcion que indica que una entidad no cumple las reglas de validacion de
 * negocio antes de ser persistida (RF-01 / RF-02).
 *
 * <p>Es una excepcion no comprobada (runtime) porque representa un error de
 * datos de entrada que debe ser corregido por quien llama (la interfaz),
 * no una condicion recuperable del flujo.</p>
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String mensaje) {
        super(mensaje);
    }
}
