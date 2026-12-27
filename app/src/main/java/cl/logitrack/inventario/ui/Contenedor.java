package cl.logitrack.inventario.ui;

import cl.logitrack.inventario.data.DatosDemo;
import cl.logitrack.inventario.data.Repositorios;
import cl.logitrack.inventario.data.mysql.ConexionMySql;
import cl.logitrack.inventario.service.AutenticacionService;
import cl.logitrack.inventario.service.InventarioService;
import cl.logitrack.inventario.service.ProductoService;
import cl.logitrack.inventario.service.UbicacionService;
import cl.logitrack.inventario.service.UsuarioService;

/**
 * Contenedor de dependencias de la aplicacion (inyeccion manual simple).
 *
 * <p>Construye los repositorios y servicios una sola vez y los expone al resto
 * de la UI. El modo de persistencia se controla con {@link #USAR_MYSQL}:</p>
 * <ul>
 *   <li>{@code false}: repositorios en memoria con datos de prueba
 *       ({@link DatosDemo}). Permite demostrar la app en el emulador sin
 *       servidor de base de datos.</li>
 *   <li>{@code true}: repositorios MySQL usando {@link #crearConexion()}.
 *       Ajustar host/credenciales al entorno virtualizado del alumno.</li>
 * </ul>
 */
public final class Contenedor {

    /** Cambiar a {@code true} para usar la persistencia real en MySQL. */
    public static final boolean USAR_MYSQL = false;

    private static Contenedor instancia;

    private final Repositorios repositorios;
    private final AutenticacionService autenticacionService;
    private final ProductoService productoService;
    private final UbicacionService ubicacionService;
    private final UsuarioService usuarioService;
    private final InventarioService inventarioService;
    private final SessionManager sessionManager;

    private Contenedor() {
        if (USAR_MYSQL) {
            repositorios = Repositorios.mysql(crearConexion());
        } else {
            repositorios = Repositorios.enMemoria();
            DatosDemo.sembrar(repositorios);
        }
        autenticacionService = new AutenticacionService(repositorios.usuarios());
        productoService = new ProductoService(repositorios.productos());
        ubicacionService = new UbicacionService(repositorios.ubicaciones());
        usuarioService = new UsuarioService(repositorios.usuarios());
        inventarioService = new InventarioService(
                repositorios.existencias(), repositorios.movimientos(), repositorios.ubicaciones());
        sessionManager = new SessionManager();
    }

    /**
     * Devuelve la instancia unica del contenedor, creandola si es necesario.
     */
    public static synchronized Contenedor get() {
        if (instancia == null) {
            instancia = new Contenedor();
        }
        return instancia;
    }

    /**
     * Parametros de conexion a MySQL. El host "10.0.2.2" corresponde al equipo
     * anfitrion visto desde el emulador de Android.
     */
    private static ConexionMySql crearConexion() {
        return new ConexionMySql("10.0.2.2", 3306, "logitrack", "logitrack_app", "cambia_esta_clave");
    }

    public AutenticacionService autenticacion() {
        return autenticacionService;
    }

    public ProductoService productos() {
        return productoService;
    }

    public UbicacionService ubicaciones() {
        return ubicacionService;
    }

    public UsuarioService usuarios() {
        return usuarioService;
    }

    public InventarioService inventario() {
        return inventarioService;
    }

    public SessionManager sesion() {
        return sessionManager;
    }
}
