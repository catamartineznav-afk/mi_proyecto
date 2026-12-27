package cl.logitrack.inventario.data;

import cl.logitrack.inventario.model.Existencia;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para {@link Existencia} (stock por ubicacion, RF-01).
 */
public interface ExistenciaDao {

    Existencia crear(Existencia existencia);

    void actualizar(Existencia existencia);

    Optional<Existencia> buscar(int productoId, int ubicacionId);

    List<Existencia> listarPorProducto(int productoId);

    List<Existencia> listarPorUbicacion(int ubicacionId);
}
