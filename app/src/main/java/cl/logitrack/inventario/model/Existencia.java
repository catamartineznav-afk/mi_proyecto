package cl.logitrack.inventario.model;

import java.util.Objects;

/**
 * Existencia: cantidad de un {@link Producto} almacenada en una {@link Ubicacion}.
 *
 * <p>Resuelve la relacion muchos-a-muchos entre productos y ubicaciones. La
 * combinacion (productoId, ubicacionId) es unica: un mismo producto solo tiene
 * un registro de stock por ubicacion.</p>
 */
public class Existencia {

    private Integer id;
    private int productoId;
    private int ubicacionId;
    private int cantidad;

    public Existencia() {
    }

    public Existencia(Integer id, int productoId, int ubicacionId, int cantidad) {
        this.id = id;
        this.productoId = productoId;
        this.ubicacionId = ubicacionId;
        this.cantidad = cantidad;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public int getUbicacionId() {
        return ubicacionId;
    }

    public void setUbicacionId(int ubicacionId) {
        this.ubicacionId = ubicacionId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Existencia)) return false;
        Existencia that = (Existencia) o;
        return productoId == that.productoId && ubicacionId == that.ubicacionId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(productoId, ubicacionId);
    }

    @Override
    public String toString() {
        return "Existencia{productoId=" + productoId + ", ubicacionId=" + ubicacionId + ", cantidad=" + cantidad + '}';
    }
}
