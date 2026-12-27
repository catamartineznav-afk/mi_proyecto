package cl.logitrack.core.db;

import cl.logitrack.core.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Proveedor central de conexiones JDBC.
 * <p>
 * En producción se configura con la URL de MySQL; en las pruebas unitarias se
 * inyecta una URL de H2 en modo de compatibilidad MySQL. De este modo la misma
 * lógica de persistencia se ejecuta sobre ambos motores sin cambios de código,
 * decisión de diseño que permite probar el acceso a datos sin un servidor MySQL.
 */
public class Database {

    private final String url;
    private final String usuario;
    private final String clave;

    public Database(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    /** Configuración por defecto para MySQL local (ajustar en despliegue). */
    public static Database mysqlPorDefecto() {
        return new Database(
            "jdbc:mysql://localhost:3306/logitrack?useSSL=false&serverTimezone=UTC",
            "logitrack_app",
            "CAMBIAR_EN_DESPLIEGUE");
    }

    /** Abre una nueva conexión. El llamador es responsable de cerrarla. */
    public Connection abrir() {
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo abrir la conexión a la base de datos", e);
        }
    }

    public String getUrl() { return url; }
}
