package cl.logitrack.inventario.data;

import cl.logitrack.inventario.model.Ubicacion;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para {@link Ubicacion} (RF-01).
 */
public interface UbicacionDao {

    Ubicacion crear(Ubicacion ubicacion);

    void actualizar(Ubicacion ubicacion);

    void eliminarLogico(int id);

    Optional<Ubicacion> buscarPorId(int id);

    Optional<Ubicacion> buscarPorCodigo(String codigo);

    List<Ubicacion> listarActivas();
}
