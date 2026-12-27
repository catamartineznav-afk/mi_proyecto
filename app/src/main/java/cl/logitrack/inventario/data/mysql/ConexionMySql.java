package cl.logitrack.inventario.data.mysql;

import cl.logitrack.inventario.data.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fabrica de conexiones JDBC a la base de datos MySQL de LogiTrack (RF-01).
 *
 * <p>Centraliza los parametros de conexion. En un escenario real estos valores
 * provienen de configuracion externa (no se versionan credenciales); para la
 * actividad se exponen como constantes documentadas que el estudiante ajusta a
 * su entorno virtualizado.</p>
 *
 * <p><b>Nota Android:</b> conectar directamente a MySQL via JDBC se usa aqui con
 * fines academicos. Las operaciones JDBC deben ejecutarse fuera del hilo
 * principal (ver {@code ui/util} y el uso de hilos/Executors en las Activities).</p>
 */
public class ConexionMySql {

    private final String url;
    private final String usuario;
    private final String password;

    /**
     * @param host     direccion del servidor MySQL (p. ej. "10.0.2.2" para el
     *                 emulador Android apuntando al host, o "localhost").
     * @param puerto   puerto del servicio (por defecto 3306).
     * @param baseDatos nombre del esquema (p. ej. "logitrack").
     * @param usuario  usuario de base de datos.
     * @param password contrasena del usuario de base de datos.
     */
    public ConexionMySql(String host, int puerto, String baseDatos, String usuario, String password) {
        this.url = "jdbc:mysql://" + host + ":" + puerto + "/" + baseDatos
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
        this.usuario = usuario;
        this.password = password;
    }

    /**
     * Abre una nueva conexion JDBC.
     *
     * @return conexion activa; el llamador es responsable de cerrarla.
     * @throws DataAccessException si no se puede establecer la conexion.
     */
    public Connection abrir() {
        try {
            // En conectores modernos (mysql-connector-j 8+) el driver se registra
            // automaticamente; se deja la carga explicita como respaldo documentado.
            return DriverManager.getConnection(url, usuario, password);
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo conectar a MySQL (" + url + ")", e);
        }
    }

    public String getUrl() {
        return url;
    }
}
