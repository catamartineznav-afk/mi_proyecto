package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.ProductoDao;
import cl.logitrack.inventario.model.Producto;
import cl.logitrack.inventario.validation.ProductoValidator;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de gestion de productos (RF-01).
 *
 * <p>Aplica validaciones, normaliza el SKU a mayusculas y garantiza que no se
 * repita el SKU entre productos.</p>
 */
public class ProductoService {

    private final ProductoDao productoDao;

    public ProductoService(ProductoDao productoDao) {
        this.productoDao = productoDao;
    }

    /**
     * Crea un nuevo producto.
     *
     * @param producto datos del producto (sin id).
     * @return producto creado con id asignado.
     * @throws cl.logitrack.inventario.validation.ValidationException si los datos no son validos.
     * @throws ServiceException si el SKU ya existe.
     */
    public Producto crear(Producto producto) {
        normalizar(producto);
        ProductoValidator.validar(producto);
        if (productoDao.buscarPorSku(producto.getSku()).isPresent()) {
            throw new ServiceException("Ya existe un producto con el SKU '" + producto.getSku() + "'");
        }
        return productoDao.crear(producto);
    }

    /**
     * Actualiza un producto existente.
     *
     * @throws ServiceException si el producto no existe o si el SKU pertenece a otro producto.
     */
    public void actualizar(Producto producto) {
        if (producto.getId() == null) {
            throw new ServiceException("El producto a actualizar debe tener id");
        }
        normalizar(producto);
        ProductoValidator.validar(producto);
        Optional<Producto> conMismoSku = productoDao.buscarPorSku(producto.getSku());
        if (conMismoSku.isPresent() && !conMismoSku.get().getId().equals(producto.getId())) {
            throw new ServiceException("El SKU '" + producto.getSku() + "' pertenece a otro producto");
        }
        productoDao.actualizar(producto);
    }

    /**
     * Baja logica de un producto.
     */
    public void eliminar(int id) {
        productoDao.eliminarLogico(id);
    }

    public Optional<Producto> buscarPorId(int id) {
        return productoDao.buscarPorId(id);
    }

    public List<Producto> listar() {
        return productoDao.listarActivos();
    }

    public List<Producto> buscar(String texto) {
        return productoDao.buscarPorTexto(texto);
    }

    private void normalizar(Producto producto) {
        if (producto == null) {
            return;
        }
        if (producto.getSku() != null) {
            producto.setSku(producto.getSku().trim().toUpperCase());
        }
        if (producto.getNombre() != null) {
            producto.setNombre(producto.getNombre().trim());
        }
    }
}
