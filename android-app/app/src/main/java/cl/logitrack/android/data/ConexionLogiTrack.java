package cl.logitrack.android.data;

import cl.logitrack.core.db.Database;
import cl.logitrack.core.model.Usuario;
import cl.logitrack.core.repository.ProductoRepository;
import cl.logitrack.core.repository.UbicacionRepository;
import cl.logitrack.core.repository.UsuarioRepository;
import cl.logitrack.core.service.ProductoService;
import cl.logitrack.core.service.UsuarioService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Punto único de acceso (singleton) a la lógica de negocio desde la UI Android.
 * <p>
 * Reutiliza el módulo {@code logitrack-core} (servicios RF-01 / RF-02 ya
 * probados con JUnit) y mantiene la sesión del usuario autenticado. El acceso
 * a MySQL se realiza siempre en un hilo en segundo plano, ya que Android no
 * permite operaciones de red en el hilo principal (UI).
 */
public final class ConexionLogiTrack {

    private static ConexionLogiTrack instancia;

    private final ProductoService productoService;
    private final UsuarioService usuarioService;
    private final ExecutorService ejecutor = Executors.newSingleThreadExecutor();

    private Usuario sesion; // usuario autenticado actual

    private ConexionLogiTrack() {
        // Ajustar la URL/credenciales al servidor MySQL del centro de datos.
        // Desde el emulador, el host de la máquina es 10.0.2.2.
        Database db = new Database(
            "jdbc:mysql://10.0.2.2:3306/logitrack?useSSL=false&serverTimezone=UTC",
            "logitrack_app",
            "CAMBIAR_EN_DESPLIEGUE");

        UbicacionRepository ubic = new UbicacionRepository(db);
        this.productoService = new ProductoService(new ProductoRepository(db), ubic);
        this.usuarioService = new UsuarioService(new UsuarioRepository(db));
    }

    public static synchronized ConexionLogiTrack get() {
        if (instancia == null) {
            instancia = new ConexionLogiTrack();
        }
        return instancia;
    }

    public ProductoService productos() { return productoService; }
    public UsuarioService usuarios() { return usuarioService; }
    public ExecutorService ejecutor() { return ejecutor; }

    public Usuario getSesion() { return sesion; }
    public void setSesion(Usuario sesion) { this.sesion = sesion; }
    public void cerrarSesion() { this.sesion = null; }
}
