package cl.logitrack.inventario.data;

import cl.logitrack.inventario.model.Categoria;
import cl.logitrack.inventario.model.Producto;
import cl.logitrack.inventario.model.Rol;
import cl.logitrack.inventario.model.Ubicacion;
import cl.logitrack.inventario.security.PasswordHasher;
import cl.logitrack.inventario.service.InventarioService;
import cl.logitrack.inventario.service.ProductoService;
import cl.logitrack.inventario.service.UbicacionService;
import cl.logitrack.inventario.service.UsuarioService;
import cl.logitrack.inventario.model.Usuario;

/**
 * Carga datos de prueba en un conjunto de {@link Repositorios} en memoria.
 *
 * <p>Se usa para la demostracion en el emulador cuando no hay un servidor MySQL
 * disponible. Nunca utiliza contrasenas reales (acorde a la instruccion de la
 * actividad "usa datos de prueba y no compartas contrasenas reales").</p>
 */
public final class DatosDemo {

    private DatosDemo() {
    }

    /**
     * Siembra usuarios, ubicaciones, productos y existencias de ejemplo.
     *
     * @param repos repositorios en memoria a poblar.
     */
    public static void sembrar(Repositorios repos) {
        // --- Usuarios (contrasenas de prueba) ---
        UsuarioService usuarios = new UsuarioService(repos.usuarios());
        usuarios.crear("Administrador LogiTrack", "admin", "admin123", Rol.ADMINISTRADOR);
        usuarios.crear("Encargado Bodega", "encargado", "bodega123", Rol.ENCARGADO_INVENTARIO);
        usuarios.crear("Operador Turno 1", "operador", "turno123", Rol.OPERADOR);

        // --- Ubicaciones ---
        UbicacionService ubicaciones = new UbicacionService(repos.ubicaciones());
        Ubicacion a01 = ubicaciones.crear(ubicacion("A-01-01", "Pasillo A, rack 01, nivel 01", "Zona A", 200));
        Ubicacion a02 = ubicaciones.crear(ubicacion("A-01-02", "Pasillo A, rack 01, nivel 02", "Zona A", 200));
        Ubicacion b01 = ubicaciones.crear(ubicacion("B-02-01", "Pasillo B, rack 02, nivel 01", "Zona B", 150));

        // --- Productos ---
        ProductoService productos = new ProductoService(repos.productos());
        Producto p1 = productos.crear(producto("PROD-001", "Caja plastica 60L", "Caja apilable", 10));
        Producto p2 = productos.crear(producto("PROD-002", "Pallet madera", "Pallet 1200x1000", 5));
        Producto p3 = productos.crear(producto("PROD-003", "Film stretch 500mm", "Rollo embalaje", 20));

        // --- Existencias iniciales (via movimientos de entrada) ---
        InventarioService inventario = new InventarioService(
                repos.existencias(), repos.movimientos(), repos.ubicaciones());
        Usuario admin = repos.usuarios().buscarPorUsername("admin").orElseThrow();
        inventario.registrarEntrada(p1.getId(), a01.getId(), 80, admin.getId());
        inventario.registrarEntrada(p2.getId(), a02.getId(), 30, admin.getId());
        inventario.registrarEntrada(p3.getId(), b01.getId(), 50, admin.getId());
    }

    private static Ubicacion ubicacion(String codigo, String desc, String zona, int capacidad) {
        return new Ubicacion(null, codigo, desc, zona, capacidad, true);
    }

    private static Producto producto(String sku, String nombre, String desc, int stockMin) {
        return new Producto(null, sku, nombre, desc, null, "UN", stockMin, true);
    }

    /** Categorias de ejemplo (referencia para el modelo normalizado). */
    public static Categoria[] categoriasEjemplo() {
        return new Categoria[]{
                new Categoria(1, "Embalaje"),
                new Categoria(2, "Almacenamiento"),
                new Categoria(3, "Insumos")
        };
    }

    /** Expuesto para documentacion: ejemplo de hash de una contrasena de prueba. */
    public static String ejemploHash() {
        return PasswordHasher.hash("admin123");
    }
}
