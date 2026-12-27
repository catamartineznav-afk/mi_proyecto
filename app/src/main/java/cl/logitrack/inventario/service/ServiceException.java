package cl.logitrack.inventario.service;

/**
 * Excepcion de regla de negocio en la capa de servicios.
 *
 * <p>Se lanza cuando una operacion es sintacticamente valida pero infringe una
 * regla del dominio (p. ej. SKU duplicado, stock insuficiente o credenciales
 * incorrectas).</p>
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String mensaje) {
        super(mensaje);
    }
}
