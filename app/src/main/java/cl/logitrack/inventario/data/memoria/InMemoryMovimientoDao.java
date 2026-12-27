package cl.logitrack.inventario.data.memoria;

import cl.logitrack.inventario.data.MovimientoDao;
import cl.logitrack.inventario.model.Movimiento;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementacion en memoria de {@link MovimientoDao} para pruebas y demostracion.
 */
public class InMemoryMovimientoDao implements MovimientoDao {

    private final List<Movimiento> datos = new ArrayList<>();
    private final AtomicInteger secuencia = new AtomicInteger(0);

    @Override
    public Movimiento registrar(Movimiento movimiento) {
        movimiento.setId(secuencia.incrementAndGet());
        datos.add(movimiento);
        return movimiento;
    }

    @Override
    public List<Movimiento> listarPorProducto(int productoId) {
        List<Movimiento> resultado = new ArrayList<>();
        for (Movimiento m : datos) {
            if (m.getProductoId() == productoId) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    @Override
    public List<Movimiento> listarUltimos(int limite) {
        int desde = Math.max(0, datos.size() - limite);
        return new ArrayList<>(datos.subList(desde, datos.size()));
    }
}
