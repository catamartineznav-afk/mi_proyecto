package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.ExistenciaDao;
import cl.logitrack.inventario.data.MovimientoDao;
import cl.logitrack.inventario.data.UbicacionDao;
import cl.logitrack.inventario.data.memoria.InMemoryExistenciaDao;
import cl.logitrack.inventario.data.memoria.InMemoryMovimientoDao;
import cl.logitrack.inventario.data.memoria.InMemoryUbicacionDao;
import cl.logitrack.inventario.model.Ubicacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias de {@link InventarioService} (RF-01).
 *
 * <p>Verifica el control de existencias: entradas, salidas (sin stock negativo),
 * traslados, trazabilidad de movimientos y respeto de la capacidad.</p>
 */
@DisplayName("InventarioService - control de existencias y movimientos")
class InventarioServiceTest {

    private static final int PRODUCTO = 1;
    private static final int USUARIO = 1;

    private ExistenciaDao existenciaDao;
    private MovimientoDao movimientoDao;
    private UbicacionDao ubicacionDao;
    private InventarioService servicio;

    private int ubicacionA;
    private int ubicacionB;

    @BeforeEach
    void preparar() {
        existenciaDao = new InMemoryExistenciaDao();
        movimientoDao = new InMemoryMovimientoDao();
        ubicacionDao = new InMemoryUbicacionDao();
        ubicacionA = ubicacionDao.crear(new Ubicacion(null, "A-01", "Rack A", "Zona A", 100, true)).getId();
        ubicacionB = ubicacionDao.crear(new Ubicacion(null, "B-01", "Rack B", "Zona B", 100, true)).getId();
        servicio = new InventarioService(existenciaDao, movimientoDao, ubicacionDao);
    }

    @Test
    @DisplayName("Una entrada aumenta el stock de la ubicacion")
    void entradaAumentaStock() {
        int total = servicio.registrarEntrada(PRODUCTO, ubicacionA, 30, USUARIO);
        assertEquals(30, total);
        assertEquals(30, servicio.stockEn(PRODUCTO, ubicacionA));
    }

    @Test
    @DisplayName("Entradas sucesivas acumulan stock")
    void entradasAcumulan() {
        servicio.registrarEntrada(PRODUCTO, ubicacionA, 30, USUARIO);
        servicio.registrarEntrada(PRODUCTO, ubicacionA, 20, USUARIO);
        assertEquals(50, servicio.stockEn(PRODUCTO, ubicacionA));
    }

    @Test
    @DisplayName("Una salida disminuye el stock")
    void salidaDisminuyeStock() {
        servicio.registrarEntrada(PRODUCTO, ubicacionA, 30, USUARIO);
        int restante = servicio.registrarSalida(PRODUCTO, ubicacionA, 10, USUARIO);
        assertEquals(20, restante);
    }

    @Test
    @DisplayName("No permite dejar el stock negativo (salida mayor al disponible)")
    void salidaMayorAlStock() {
        servicio.registrarEntrada(PRODUCTO, ubicacionA, 5, USUARIO);
        ServiceException ex = assertThrows(ServiceException.class,
                () -> servicio.registrarSalida(PRODUCTO, ubicacionA, 10, USUARIO));
        assertEquals(5, servicio.stockEn(PRODUCTO, ubicacionA), "El stock no debe cambiar tras el rechazo");
        org.junit.jupiter.api.Assertions.assertTrue(ex.getMessage().toLowerCase().contains("insuficiente"));
    }

    @Test
    @DisplayName("Rechaza cantidad menor o igual a cero")
    void cantidadInvalida() {
        assertThrows(ServiceException.class, () -> servicio.registrarEntrada(PRODUCTO, ubicacionA, 0, USUARIO));
        assertThrows(ServiceException.class, () -> servicio.registrarEntrada(PRODUCTO, ubicacionA, -3, USUARIO));
    }

    @Test
    @DisplayName("El traslado mueve stock de una ubicacion a otra")
    void trasladoMueveStock() {
        servicio.registrarEntrada(PRODUCTO, ubicacionA, 40, USUARIO);
        servicio.trasladar(PRODUCTO, ubicacionA, ubicacionB, 15, USUARIO);
        assertEquals(25, servicio.stockEn(PRODUCTO, ubicacionA));
        assertEquals(15, servicio.stockEn(PRODUCTO, ubicacionB));
        assertEquals(40, servicio.stockTotal(PRODUCTO), "El stock total se conserva en un traslado");
    }

    @Test
    @DisplayName("Rechaza traslado a la misma ubicacion")
    void trasladoMismaUbicacion() {
        servicio.registrarEntrada(PRODUCTO, ubicacionA, 40, USUARIO);
        assertThrows(ServiceException.class,
                () -> servicio.trasladar(PRODUCTO, ubicacionA, ubicacionA, 10, USUARIO));
    }

    @Test
    @DisplayName("No permite superar la capacidad de la ubicacion")
    void superaCapacidad() {
        // Capacidad de A-01 es 100.
        ServiceException ex = assertThrows(ServiceException.class,
                () -> servicio.registrarEntrada(PRODUCTO, ubicacionA, 150, USUARIO));
        org.junit.jupiter.api.Assertions.assertTrue(ex.getMessage().toLowerCase().contains("capacidad"));
    }

    @Test
    @DisplayName("Cada operacion queda registrada como movimiento (trazabilidad)")
    void registraMovimientos() {
        servicio.registrarEntrada(PRODUCTO, ubicacionA, 40, USUARIO);
        servicio.registrarSalida(PRODUCTO, ubicacionA, 10, USUARIO);
        servicio.trasladar(PRODUCTO, ubicacionA, ubicacionB, 5, USUARIO);
        assertEquals(3, movimientoDao.listarPorProducto(PRODUCTO).size());
    }
}
