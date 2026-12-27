package cl.logitrack.core.exception;

/**
 * Envuelve errores de acceso a datos (SQLException) para que las capas
 * superiores no dependan de la API JDBC. Corresponde a "falla de persistencia"
 * y "conexión no disponible" de los requerimientos.
 */
public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
