package cl.logitrack.core.demo;

import cl.logitrack.core.db.Database;
import cl.logitrack.core.model.Producto;
import cl.logitrack.core.model.Ubicacion;
import cl.logitrack.core.model.Usuario;
import cl.logitrack.core.repository.ProductoRepository;
import cl.logitrack.core.repository.UbicacionRepository;
import cl.logitrack.core.repository.UsuarioRepository;
import cl.logitrack.core.service.ProductoService;
import cl.logitrack.core.service.UsuarioService;

import java.util.Optional;

/**
 * Demostración ejecutable de la lógica de LogiTrack contra la base de datos
 * configurada (por defecto MySQL). Reutiliza EXACTAMENTE los mismos servicios
 * que consume la aplicación Android, por lo que evidencia el funcionamiento
 * de RF-01 y RF-02 de forma reproducible sin depender del emulador.
 *
 * Uso:  java -cp ... cl.logitrack.core.demo.DemoConsola
 *       (requiere una base MySQL con db/schema_mysql.sql y db/seed_mysql.sql)
 */
public class DemoConsola {

    public static void main(String[] args) {
        Database db = Database.mysqlPorDefecto();

        UbicacionRepository ubicaciones = new UbicacionRepository(db);
        ProductoRepository productosRepo = new ProductoRepository(db);
        UsuarioRepository usuariosRepo = new UsuarioRepository(db);

        ProductoService productos = new ProductoService(productosRepo, ubicaciones);
        UsuarioService usuarios = new UsuarioService(usuariosRepo);

        System.out.println("== LogiTrack Solutions - Demo de consola ==");

        // 1) Autenticación (RF-02)
        Optional<Usuario> sesion = usuarios.autenticar("admin", "Admin123");
        System.out.println("Login admin: " + (sesion.isPresent() ? "OK" : "FALLÓ"));
        if (sesion.isEmpty()) {
            return;
        }
        Usuario admin = sesion.get();

        // 2) Alta de ubicación y producto (RF-01)
        Ubicacion u = ubicaciones.buscarPorCodigo("CD-A-01")
            .orElseGet(() -> ubicaciones.insertar(new Ubicacion("CD-A-01", "Rack 01", 500)));
        Producto p = productos.registrar(
            new Producto("SKU-DEMO", "Producto demo", "Alta desde consola", 25, u.getId()));
        System.out.println("Producto registrado: " + p + " (id=" + p.getId() + ")");

        // 3) Consulta (RF-01)
        System.out.println("Inventario en " + u.getCodigo() + ":");
        productos.listarPorUbicacion(u.getId()).forEach(x -> System.out.println("  - " + x));

        // 4) Alta de usuario por el administrador (RF-02)
        //    rol 2 = ENCARGADO_INVENTARIO (ver db/seed_mysql.sql)
        final int ROL_ENCARGADO = 2;
        usuarios.registrar(admin, new Usuario("demo", "Usuario Demo", ROL_ENCARGADO), "Clave2026");
        System.out.println("Usuarios: ");
        usuarios.listar().forEach(x -> System.out.println("  - " + x));
    }
}
