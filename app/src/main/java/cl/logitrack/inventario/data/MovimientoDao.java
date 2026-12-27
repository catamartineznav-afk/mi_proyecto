package cl.logitrack.inventario.data;

import cl.logitrack.inventario.model.Movimiento;

import java.util.List;

/**
 * Contrato de acceso a datos para {@link Movimiento} (trazabilidad, RF-01).
 */
public interface MovimientoDao {

    Movimiento registrar(Movimiento movimiento);

    List<Movimiento> listarPorProducto(int productoId);

    List<Movimiento> listarUltimos(int limite);
}
