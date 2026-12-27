package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.ProductoDao;
import cl.logitrack.inventario.data.memoria.InMemoryProductoDao;
import cl.logitrack.inventario.model.Producto;
import cl.logitrack.inventario.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link ProductoService} (RF-01).
 */
@DisplayName("ProductoService - gestion de productos")
class ProductoServiceTest {

    private ProductoDao dao;
    private ProductoService servicio;

    @BeforeEach
    void preparar() {
        dao = new InMemoryProductoDao();
        servicio = new ProductoService(dao);
    }

    private Producto nuevo(String sku, String nombre) {
        Producto p = new Producto();
        p.setSku(sku);
        p.setNombre(nombre);
        p.setUnidadMedida("UN");
        p.setStockMinimo(1);
        return p;
    }

    @Test
    @DisplayName("Crea un producto y le asigna id")
    void crearAsignaId() {
        Producto creado = servicio.crear(nuevo("PROD-001", "Caja plastica"));
        assertNotNull(creado.getId());
        assertEquals(1, servicio.listar().size());
    }

    @Test
    @DisplayName("Normaliza el SKU a mayusculas")
    void normalizaSku() {
        Producto creado = servicio.crear(nuevo("prod-010", "Pallet madera"));
        assertEquals("PROD-010", creado.getSku());
    }

    @Test
    @DisplayName("Rechaza SKU duplicado")
    void rechazaSkuDuplicado() {
        servicio.crear(nuevo("PROD-001", "Caja plastica"));
        ServiceException ex = assertThrows(ServiceException.class,
                () -> servicio.crear(nuevo("PROD-001", "Otra caja")));
        assertTrue(ex.getMessage().contains("PROD-001"));
    }

    @Test
    @DisplayName("Rechaza datos invalidos al crear")
    void rechazaDatosInvalidos() {
        assertThrows(ValidationException.class, () -> servicio.crear(nuevo("", "Sin sku")));
    }

    @Test
    @DisplayName("Actualiza un producto existente")
    void actualizar() {
        Producto creado = servicio.crear(nuevo("PROD-001", "Caja plastica"));
        creado.setNombre("Caja plastica reforzada");
        servicio.actualizar(creado);
        assertEquals("Caja plastica reforzada", servicio.buscarPorId(creado.getId()).orElseThrow().getNombre());
    }

    @Test
    @DisplayName("No permite que el SKU de un producto choque con otro al actualizar")
    void actualizarConSkuDeOtro() {
        servicio.crear(nuevo("PROD-001", "Caja plastica"));
        Producto segundo = servicio.crear(nuevo("PROD-002", "Pallet"));
        segundo.setSku("PROD-001");
        assertThrows(ServiceException.class, () -> servicio.actualizar(segundo));
    }

    @Test
    @DisplayName("La baja logica retira el producto del listado activo")
    void bajaLogica() {
        Producto creado = servicio.crear(nuevo("PROD-001", "Caja plastica"));
        servicio.eliminar(creado.getId());
        assertTrue(servicio.listar().isEmpty());
        assertFalse(servicio.buscarPorId(creado.getId()).orElseThrow().isActivo());
    }

    @Test
    @DisplayName("Busca productos por texto en nombre o SKU")
    void buscarPorTexto() {
        servicio.crear(nuevo("PROD-001", "Caja plastica"));
        servicio.crear(nuevo("PALL-001", "Pallet madera"));
        assertEquals(1, servicio.buscar("caja").size());
        assertEquals(1, servicio.buscar("PALL").size());
    }
}
