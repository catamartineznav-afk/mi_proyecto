package cl.logitrack.core.service;

import cl.logitrack.core.exception.DuplicadoException;
import cl.logitrack.core.exception.NoEncontradoException;
import cl.logitrack.core.model.Producto;
import cl.logitrack.core.repository.ProductoRepository;
import cl.logitrack.core.repository.UbicacionRepository;
import cl.logitrack.core.util.Validaciones;

import java.util.List;

/**
 * Casos de uso de productos y ubicaciones (RF-01).
 * Aplica las validaciones y traduce las reglas de negocio del requerimiento:
 * campos obligatorios, SKU único, ubicación existente y stock no negativo.
 */
public class ProductoService {

    private final ProductoRepository productos;
    private final UbicacionRepository ubicaciones;

    public ProductoService(ProductoRepository productos, UbicacionRepository ubicaciones) {
        this.productos = productos;
        this.ubicaciones = ubicaciones;
    }

    /**
     * Registra un producto validando el requerimiento RF-01.
     *
     * @throws cl.logitrack.core.exception.ValidationException campos incompletos o stock negativo
     * @throws DuplicadoException   SKU ya existente
     * @throws NoEncontradoException ubicación inexistente
     */
    public Producto registrar(Producto p) {
        validarDatos(p);

        if (productos.buscarPorSku(p.getSku()).isPresent()) {
            throw new DuplicadoException("Ya existe un producto con el SKU '" + p.getSku() + "'.");
        }
        if (!ubicaciones.existe(p.getUbicacionId())) {
            throw new NoEncontradoException("La ubicación indicada no existe.");
        }
        return productos.insertar(p);
    }

    /**
     * Actualiza datos o ubicación de un producto existente (flujo alterno RF-01).
     */
    public Producto actualizar(Producto p) {
        if (p.getId() == null) {
            throw new NoEncontradoException("El producto a actualizar no tiene identificador.");
        }
        validarDatos(p);
        if (!ubicaciones.existe(p.getUbicacionId())) {
            throw new NoEncontradoException("La ubicación indicada no existe.");
        }
        productos.actualizar(p);
        return p;
    }

    /** Consulta por SKU sin realizar cambios (flujo alterno RF-01). */
    public Producto consultarPorSku(String sku) {
        Validaciones.requiereTexto(sku, "sku");
        return productos.buscarPorSku(sku)
            .orElseThrow(() -> new NoEncontradoException("No existe un producto con el SKU '" + sku + "'."));
    }

    public List<Producto> listar() {
        return productos.listar();
    }

    public List<Producto> listarPorUbicacion(int ubicacionId) {
        if (!ubicaciones.existe(ubicacionId)) {
            throw new NoEncontradoException("La ubicación indicada no existe.");
        }
        return productos.listarPorUbicacion(ubicacionId);
    }

    private void validarDatos(Producto p) {
        Validaciones.requiereTexto(p.getSku(), "sku");
        Validaciones.requiereTexto(p.getNombre(), "nombre");
        Validaciones.largoMaximo(p.getSku(), 30, "sku");
        Validaciones.largoMaximo(p.getNombre(), 100, "nombre");
        Validaciones.noNegativo(p.getStock(), "stock");
        if (p.getUbicacionId() == null) {
            throw new cl.logitrack.core.exception.ValidationException(
                "El producto debe estar asociado a una ubicación.");
        }
    }
}
