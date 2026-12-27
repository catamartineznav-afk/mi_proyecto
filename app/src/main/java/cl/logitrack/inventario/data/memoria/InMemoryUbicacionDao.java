package cl.logitrack.inventario.data.memoria;

import cl.logitrack.inventario.data.UbicacionDao;
import cl.logitrack.inventario.model.Ubicacion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementacion en memoria de {@link UbicacionDao} para pruebas y demostracion.
 */
public class InMemoryUbicacionDao implements UbicacionDao {

    private final Map<Integer, Ubicacion> datos = new LinkedHashMap<>();
    private final AtomicInteger secuencia = new AtomicInteger(0);

    @Override
    public Ubicacion crear(Ubicacion ubicacion) {
        int id = secuencia.incrementAndGet();
        ubicacion.setId(id);
        datos.put(id, copiar(ubicacion));
        return ubicacion;
    }

    @Override
    public void actualizar(Ubicacion ubicacion) {
        if (ubicacion.getId() == null || !datos.containsKey(ubicacion.getId())) {
            throw new IllegalArgumentException("Ubicacion inexistente: " + ubicacion.getId());
        }
        datos.put(ubicacion.getId(), copiar(ubicacion));
    }

    @Override
    public void eliminarLogico(int id) {
        Ubicacion u = datos.get(id);
        if (u != null) {
            u.setActivo(false);
        }
    }

    @Override
    public Optional<Ubicacion> buscarPorId(int id) {
        Ubicacion u = datos.get(id);
        return u == null ? Optional.empty() : Optional.of(copiar(u));
    }

    @Override
    public Optional<Ubicacion> buscarPorCodigo(String codigo) {
        return datos.values().stream()
                .filter(u -> u.getCodigo().equalsIgnoreCase(codigo))
                .findFirst()
                .map(this::copiar);
    }

    @Override
    public List<Ubicacion> listarActivas() {
        List<Ubicacion> resultado = new ArrayList<>();
        for (Ubicacion u : datos.values()) {
            if (u.isActivo()) {
                resultado.add(copiar(u));
            }
        }
        return resultado;
    }

    private Ubicacion copiar(Ubicacion u) {
        return new Ubicacion(u.getId(), u.getCodigo(), u.getDescripcion(), u.getZona(),
                u.getCapacidad(), u.isActivo());
    }
}
