package cl.logitrack.core.service;

import cl.logitrack.core.TestBaseDatos;
import cl.logitrack.core.db.Database;
import cl.logitrack.core.exception.DuplicadoException;
import cl.logitrack.core.exception.NoEncontradoException;
import cl.logitrack.core.exception.ValidationException;
import cl.logitrack.core.model.Producto;
import cl.logitrack.core.model.Ubicacion;
import cl.logitrack.core.repository.ProductoRepository;
import cl.logitrack.core.repository.UbicacionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias del requerimiento RF-01 (productos y ubicaciones).
 * Ejercita entradas válidas, inválidas y de límite.
 */
class ProductoServiceTest {

    private ProductoService service;
    private UbicacionRepository ubicaciones;
    private int ubicacionId;

    @BeforeEach
    void preparar() {
        Database db = TestBaseDatos.nueva();
        ProductoRepository productos = new ProductoRepository(db);
        ubicaciones = new UbicacionRepository(db);
        service = new ProductoService(productos, ubicaciones);
        // Ubicación válida de apoyo
        Ubicacion u = ubicaciones.insertar(new Ubicacion("CD-A-01", "Rack 01", 500));
        ubicacionId = u.getId();
    }

    @Test
    @DisplayName("PU-01 Registrar producto válido lo persiste con ID")
    void registrarProductoValido() {
        Producto p = service.registrar(
            new Producto("SKU-1", "Caja 20L", "Contenedor", 100, ubicacionId));

        assertNotNull(p.getId(), "El producto debe recibir un ID generado");
        Producto guardado = service.consultarPorSku("SKU-1");
        assertEquals("Caja 20L", guardado.getNombre());
        assertEquals(100, guardado.getStock());
    }

    @Test
    @DisplayName("PU-02 SKU duplicado lanza DuplicadoException")
    void registrarSkuDuplicado() {
        service.registrar(new Producto("SKU-1", "Caja", "x", 10, ubicacionId));
        DuplicadoException ex = assertThrows(DuplicadoException.class,
            () -> service.registrar(new Producto("SKU-1", "Otra", "y", 5, ubicacionId)));
        assertTrue(ex.getMessage().contains("SKU-1"));
    }

    @Test
    @DisplayName("PU-03 Ubicación inexistente lanza NoEncontradoException")
    void registrarUbicacionInexistente() {
        assertThrows(NoEncontradoException.class,
            () -> service.registrar(new Producto("SKU-2", "Caja", "x", 10, 9999)));
    }

    @Test
    @DisplayName("PU-04 Campos incompletos (SKU vacío) lanza ValidationException")
    void registrarCamposIncompletos() {
        assertThrows(ValidationException.class,
            () -> service.registrar(new Producto("  ", "Caja", "x", 10, ubicacionId)));
    }

    @Test
    @DisplayName("PU-05 Límite: stock negativo lanza ValidationException")
    void registrarStockNegativo() {
        assertThrows(ValidationException.class,
            () -> service.registrar(new Producto("SKU-3", "Caja", "x", -1, ubicacionId)));
    }

    @Test
    @DisplayName("PU-06 Límite: stock cero es válido")
    void registrarStockCero() {
        Producto p = service.registrar(new Producto("SKU-4", "Caja", "x", 0, ubicacionId));
        assertEquals(0, p.getStock());
    }

    @Test
    @DisplayName("PU-07 Actualizar cambia stock y ubicación")
    void actualizarProducto() {
        Producto p = service.registrar(new Producto("SKU-5", "Caja", "x", 10, ubicacionId));
        Ubicacion otra = ubicaciones.insertar(new Ubicacion("CD-B-01", "Zona fría", 200));

        p.setStock(55);
        p.setUbicacionId(otra.getId());
        service.actualizar(p);

        Producto actualizado = service.consultarPorSku("SKU-5");
        assertEquals(55, actualizado.getStock());
        assertEquals(otra.getId(), actualizado.getUbicacionId());
    }

    @Test
    @DisplayName("PU-08 Consultar SKU inexistente lanza NoEncontradoException")
    void consultarInexistente() {
        assertThrows(NoEncontradoException.class, () -> service.consultarPorSku("NO-EXISTE"));
    }

    @Test
    @DisplayName("PU-09 Listar por ubicación devuelve solo sus productos")
    void listarPorUbicacion() {
        Ubicacion otra = ubicaciones.insertar(new Ubicacion("CD-B-02", "Rack B2", 100));
        service.registrar(new Producto("SKU-6", "A", "x", 1, ubicacionId));
        service.registrar(new Producto("SKU-7", "B", "x", 2, ubicacionId));
        service.registrar(new Producto("SKU-8", "C", "x", 3, otra.getId()));

        List<Producto> enA = service.listarPorUbicacion(ubicacionId);
        assertEquals(2, enA.size());
        assertTrue(enA.stream().allMatch(p -> p.getUbicacionId().equals(ubicacionId)));
    }
}
