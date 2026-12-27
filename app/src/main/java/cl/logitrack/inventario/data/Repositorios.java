package cl.logitrack.inventario.data;

import cl.logitrack.inventario.data.memoria.InMemoryExistenciaDao;
import cl.logitrack.inventario.data.memoria.InMemoryMovimientoDao;
import cl.logitrack.inventario.data.memoria.InMemoryProductoDao;
import cl.logitrack.inventario.data.memoria.InMemoryUbicacionDao;
import cl.logitrack.inventario.data.memoria.InMemoryUsuarioDao;
import cl.logitrack.inventario.data.mysql.ConexionMySql;
import cl.logitrack.inventario.data.mysql.MySqlExistenciaDao;
import cl.logitrack.inventario.data.mysql.MySqlMovimientoDao;
import cl.logitrack.inventario.data.mysql.MySqlProductoDao;
import cl.logitrack.inventario.data.mysql.MySqlUbicacionDao;
import cl.logitrack.inventario.data.mysql.MySqlUsuarioDao;

/**
 * Contenedor de los DAO de la aplicacion (patron Factory / Service Locator).
 *
 * <p>Permite construir el conjunto de repositorios sobre MySQL (produccion) o en
 * memoria (demostracion sin servidor y pruebas). La capa de UI y de servicios
 * dependen de las interfaces DAO, nunca de una implementacion concreta.</p>
 */
public class Repositorios {

    private final ProductoDao productoDao;
    private final UbicacionDao ubicacionDao;
    private final UsuarioDao usuarioDao;
    private final ExistenciaDao existenciaDao;
    private final MovimientoDao movimientoDao;

    private Repositorios(ProductoDao productoDao, UbicacionDao ubicacionDao, UsuarioDao usuarioDao,
                         ExistenciaDao existenciaDao, MovimientoDao movimientoDao) {
        this.productoDao = productoDao;
        this.ubicacionDao = ubicacionDao;
        this.usuarioDao = usuarioDao;
        this.existenciaDao = existenciaDao;
        this.movimientoDao = movimientoDao;
    }

    /**
     * Crea repositorios en memoria (para demostracion y pruebas).
     */
    public static Repositorios enMemoria() {
        return new Repositorios(
                new InMemoryProductoDao(),
                new InMemoryUbicacionDao(),
                new InMemoryUsuarioDao(),
                new InMemoryExistenciaDao(),
                new InMemoryMovimientoDao());
    }

    /**
     * Crea repositorios respaldados por MySQL.
     *
     * @param conexion fabrica de conexiones configurada con el entorno del alumno.
     */
    public static Repositorios mysql(ConexionMySql conexion) {
        return new Repositorios(
                new MySqlProductoDao(conexion),
                new MySqlUbicacionDao(conexion),
                new MySqlUsuarioDao(conexion),
                new MySqlExistenciaDao(conexion),
                new MySqlMovimientoDao(conexion));
    }

    public ProductoDao productos() {
        return productoDao;
    }

    public UbicacionDao ubicaciones() {
        return ubicacionDao;
    }

    public UsuarioDao usuarios() {
        return usuarioDao;
    }

    public ExistenciaDao existencias() {
        return existenciaDao;
    }

    public MovimientoDao movimientos() {
        return movimientoDao;
    }
}
