package cl.logitrack.inventario.data;

import cl.logitrack.inventario.model.Producto;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para {@link Producto} (patron DAO, RF-01).
 *
 * <p>Definir la persistencia como interfaz permite tener una implementacion en
 * memoria (para pruebas y demostracion) y otra sobre MySQL (produccion),
 * manteniendo la capa de servicios independiente del motor de datos.</p>
 */
public interface ProductoDao {

    /**
     * Inserta un producto y devuelve el mismo objeto con su id asignado.
     */
    Producto crear(Producto producto);

    /**
     * Actualiza un producto existente identificado por su id.
     */
    void actualizar(Producto producto);

    /**
     * Baja logica: marca el producto como inactivo.
     */
    void eliminarLogico(int id);

    /**
     * Busca un producto por su identificador interno.
     */
    Optional<Producto> buscarPorId(int id);

    /**
     * Busca un producto por su SKU (identificador de negocio).
     */
    Optional<Producto> buscarPorSku(String sku);

    /**
     * Lista todos los productos activos.
     */
    List<Producto> listarActivos();

    /**
     * Busca productos cuyo nombre o SKU contengan el texto indicado.
     */
    List<Producto> buscarPorTexto(String texto);
}
