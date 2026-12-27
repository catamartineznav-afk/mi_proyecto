package cl.logitrack.inventario.data;

/**
 * Excepcion que envuelve errores de la capa de acceso a datos (p. ej. fallas de
 * conexion o SQL). Desacopla al resto de la aplicacion de {@code SQLException}.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String mensaje) {
        super(mensaje);
    }

    public DataAccessException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
