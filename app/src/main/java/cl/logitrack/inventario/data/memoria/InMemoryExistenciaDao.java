package cl.logitrack.inventario.data.memoria;

import cl.logitrack.inventario.data.ExistenciaDao;
import cl.logitrack.inventario.model.Existencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementacion en memoria de {@link ExistenciaDao} para pruebas y demostracion.
 */
public class InMemoryExistenciaDao implements ExistenciaDao {

    private final List<Existencia> datos = new ArrayList<>();
    private final AtomicInteger secuencia = new AtomicInteger(0);

    @Override
    public Existencia crear(Existencia existencia) {
        existencia.setId(secuencia.incrementAndGet());
        datos.add(copiar(existencia));
        return existencia;
    }

    @Override
    public void actualizar(Existencia existencia) {
        for (int i = 0; i < datos.size(); i++) {
            if (datos.get(i).getId().equals(existencia.getId())) {
                datos.set(i, copiar(existencia));
                return;
            }
        }
        throw new IllegalArgumentException("Existencia inexistente: " + existencia.getId());
    }

    @Override
    public Optional<Existencia> buscar(int productoId, int ubicacionId) {
        return datos.stream()
                .filter(e -> e.getProductoId() == productoId && e.getUbicacionId() == ubicacionId)
                .findFirst()
                .map(this::copiar);
    }

    @Override
    public List<Existencia> listarPorProducto(int productoId) {
        List<Existencia> resultado = new ArrayList<>();
        for (Existencia e : datos) {
            if (e.getProductoId() == productoId) {
                resultado.add(copiar(e));
            }
        }
        return resultado;
    }

    @Override
    public List<Existencia> listarPorUbicacion(int ubicacionId) {
        List<Existencia> resultado = new ArrayList<>();
        for (Existencia e : datos) {
            if (e.getUbicacionId() == ubicacionId) {
                resultado.add(copiar(e));
            }
        }
        return resultado;
    }

    private Existencia copiar(Existencia e) {
        return new Existencia(e.getId(), e.getProductoId(), e.getUbicacionId(), e.getCantidad());
    }
}
