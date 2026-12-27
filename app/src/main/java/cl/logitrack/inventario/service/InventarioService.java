package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.ExistenciaDao;
import cl.logitrack.inventario.data.MovimientoDao;
import cl.logitrack.inventario.data.UbicacionDao;
import cl.logitrack.inventario.model.Existencia;
import cl.logitrack.inventario.model.Movimiento;
import cl.logitrack.inventario.model.TipoMovimiento;
import cl.logitrack.inventario.model.Ubicacion;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Servicio de control de existencias y movimientos (RF-01).
 *
 * <p>Concentra las reglas criticas del inventario:</p>
 * <ul>
 *   <li>Las entradas aumentan el stock del producto en una ubicacion.</li>
 *   <li>Las salidas disminuyen el stock y nunca pueden dejarlo negativo.</li>
 *   <li>Los traslados mueven stock entre dos ubicaciones distintas.</li>
 *   <li>Toda operacion queda registrada como {@link Movimiento} (trazabilidad).</li>
 *   <li>No se puede superar la capacidad declarada de la ubicacion.</li>
 * </ul>
 */
public class InventarioService {

    private final ExistenciaDao existenciaDao;
    private final MovimientoDao movimientoDao;
    private final UbicacionDao ubicacionDao;

    public InventarioService(ExistenciaDao existenciaDao, MovimientoDao movimientoDao, UbicacionDao ubicacionDao) {
        this.existenciaDao = existenciaDao;
        this.movimientoDao = movimientoDao;
        this.ubicacionDao = ubicacionDao;
    }

    /**
     * Registra una entrada de existencias a una ubicacion.
     *
     * @return cantidad total del producto en la ubicacion despues de la entrada.
     * @throws ServiceException si la cantidad es invalida o se supera la capacidad.
     */
    public int registrarEntrada(int productoId, int ubicacionId, int cantidad, int usuarioId) {
        validarCantidad(cantidad);
        verificarCapacidad(ubicacionId, cantidad);

        Existencia existencia = obtenerOCrear(productoId, ubicacionId);
        existencia.setCantidad(existencia.getCantidad() + cantidad);
        persistir(existencia);

        registrarMovimiento(productoId, null, ubicacionId, TipoMovimiento.ENTRADA, cantidad, usuarioId);
        return existencia.getCantidad();
    }

    /**
     * Registra una salida de existencias desde una ubicacion.
     *
     * @return cantidad restante del producto en la ubicacion.
     * @throws ServiceException si la cantidad es invalida o el stock es insuficiente.
     */
    public int registrarSalida(int productoId, int ubicacionId, int cantidad, int usuarioId) {
        validarCantidad(cantidad);
        Existencia existencia = existenciaDao.buscar(productoId, ubicacionId)
                .orElseThrow(() -> new ServiceException("No hay existencias del producto en la ubicacion"));
        if (cantidad > existencia.getCantidad()) {
            throw new ServiceException("Stock insuficiente: disponible " + existencia.getCantidad()
                    + ", solicitado " + cantidad);
        }
        existencia.setCantidad(existencia.getCantidad() - cantidad);
        existenciaDao.actualizar(existencia);

        registrarMovimiento(productoId, ubicacionId, null, TipoMovimiento.SALIDA, cantidad, usuarioId);
        return existencia.getCantidad();
    }

    /**
     * Traslada existencias de una ubicacion a otra.
     *
     * @throws ServiceException si las ubicaciones coinciden, el stock es insuficiente
     *                          o se supera la capacidad del destino.
     */
    public void trasladar(int productoId, int ubicacionOrigenId, int ubicacionDestinoId, int cantidad, int usuarioId) {
        if (ubicacionOrigenId == ubicacionDestinoId) {
            throw new ServiceException("La ubicacion de origen y destino no pueden ser la misma");
        }
        validarCantidad(cantidad);
        verificarCapacidad(ubicacionDestinoId, cantidad);

        Existencia origen = existenciaDao.buscar(productoId, ubicacionOrigenId)
                .orElseThrow(() -> new ServiceException("No hay existencias en la ubicacion de origen"));
        if (cantidad > origen.getCantidad()) {
            throw new ServiceException("Stock insuficiente en origen: disponible " + origen.getCantidad());
        }
        origen.setCantidad(origen.getCantidad() - cantidad);
        existenciaDao.actualizar(origen);

        Existencia destino = obtenerOCrear(productoId, ubicacionDestinoId);
        destino.setCantidad(destino.getCantidad() + cantidad);
        persistir(destino);

        registrarMovimiento(productoId, ubicacionOrigenId, ubicacionDestinoId,
                TipoMovimiento.TRASLADO, cantidad, usuarioId);
    }

    /**
     * Devuelve la cantidad disponible de un producto en una ubicacion.
     */
    public int stockEn(int productoId, int ubicacionId) {
        return existenciaDao.buscar(productoId, ubicacionId)
                .map(Existencia::getCantidad)
                .orElse(0);
    }

    /**
     * Devuelve el stock total de un producto sumando todas sus ubicaciones.
     */
    public int stockTotal(int productoId) {
        return existenciaDao.listarPorProducto(productoId).stream()
                .mapToInt(Existencia::getCantidad)
                .sum();
    }

    // ------------------------------------------------------------------
    // Metodos auxiliares privados
    // ------------------------------------------------------------------

    private void validarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new ServiceException("La cantidad debe ser mayor que cero");
        }
    }

    private void verificarCapacidad(int ubicacionId, int cantidadAgregar) {
        Optional<Ubicacion> ubicacion = ubicacionDao.buscarPorId(ubicacionId);
        if (ubicacion.isEmpty()) {
            return; // La validacion de existencia de la ubicacion es responsabilidad del llamador.
        }
        int ocupado = existenciaDao.listarPorUbicacion(ubicacionId).stream()
                .mapToInt(Existencia::getCantidad)
                .sum();
        if (ocupado + cantidadAgregar > ubicacion.get().getCapacidad()) {
            throw new ServiceException("Se supera la capacidad de la ubicacion (capacidad "
                    + ubicacion.get().getCapacidad() + ", ocupado " + ocupado + ")");
        }
    }

    private Existencia obtenerOCrear(int productoId, int ubicacionId) {
        return existenciaDao.buscar(productoId, ubicacionId)
                .orElseGet(() -> new Existencia(null, productoId, ubicacionId, 0));
    }

    private void persistir(Existencia existencia) {
        if (existencia.getId() == null) {
            existenciaDao.crear(existencia);
        } else {
            existenciaDao.actualizar(existencia);
        }
    }

    private void registrarMovimiento(int productoId, Integer origenId, Integer destinoId,
                                     TipoMovimiento tipo, int cantidad, int usuarioId) {
        Movimiento movimiento = new Movimiento(null, productoId, origenId, destinoId,
                tipo, cantidad, usuarioId, LocalDateTime.now());
        movimientoDao.registrar(movimiento);
    }
}
