package cl.logitrack.inventario.data.memoria;

import cl.logitrack.inventario.data.ProductoDao;
import cl.logitrack.inventario.model.Producto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementacion en memoria de {@link ProductoDao}.
 *
 * <p>Se usa en las pruebas unitarias (sin dependencia de base de datos) y como
 * respaldo para la demostracion en el emulador cuando no hay servidor MySQL.</p>
 */
public class InMemoryProductoDao implements ProductoDao {

    private final Map<Integer, Producto> datos = new LinkedHashMap<>();
    private final AtomicInteger secuencia = new AtomicInteger(0);

    @Override
    public Producto crear(Producto producto) {
        int id = secuencia.incrementAndGet();
        producto.setId(id);
        datos.put(id, copiar(producto));
        return producto;
    }

    @Override
    public void actualizar(Producto producto) {
        if (producto.getId() == null || !datos.containsKey(producto.getId())) {
            throw new IllegalArgumentException("Producto inexistente: " + producto.getId());
        }
        datos.put(producto.getId(), copiar(producto));
    }

    @Override
    public void eliminarLogico(int id) {
        Producto p = datos.get(id);
        if (p != null) {
            p.setActivo(false);
        }
    }

    @Override
    public Optional<Producto> buscarPorId(int id) {
        Producto p = datos.get(id);
        return p == null ? Optional.empty() : Optional.of(copiar(p));
    }

    @Override
    public Optional<Producto> buscarPorSku(String sku) {
        return datos.values().stream()
                .filter(p -> p.getSku().equalsIgnoreCase(sku))
                .findFirst()
                .map(this::copiar);
    }

    @Override
    public List<Producto> listarActivos() {
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : datos.values()) {
            if (p.isActivo()) {
                resultado.add(copiar(p));
            }
        }
        return resultado;
    }

    @Override
    public List<Producto> buscarPorTexto(String texto) {
        String t = texto == null ? "" : texto.toLowerCase();
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : datos.values()) {
            if (p.isActivo()
                    && (p.getNombre().toLowerCase().contains(t) || p.getSku().toLowerCase().contains(t))) {
                resultado.add(copiar(p));
            }
        }
        return resultado;
    }

    private Producto copiar(Producto p) {
        return new Producto(p.getId(), p.getSku(), p.getNombre(), p.getDescripcion(),
                p.getCategoriaId(), p.getUnidadMedida(), p.getStockMinimo(), p.isActivo());
    }
}
