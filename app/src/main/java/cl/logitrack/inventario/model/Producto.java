package cl.logitrack.inventario.model;

import java.util.Objects;

/**
 * Producto administrado en los centros de distribucion (RF-01).
 *
 * <p>El {@code sku} (Stock Keeping Unit) es el identificador de negocio unico
 * del producto. {@code stockMinimo} se usa para alertas de reposicion. La baja
 * se realiza de forma logica a traves del campo {@code activo}.</p>
 */
public class Producto {

    private Integer id;
    private String sku;
    private String nombre;
    private String descripcion;
    private Integer categoriaId;
    private String unidadMedida;
    private int stockMinimo;
    private boolean activo;

    public Producto() {
        this.activo = true;
        this.unidadMedida = "UN";
    }

    public Producto(Integer id, String sku, String nombre, String descripcion,
                    Integer categoriaId, String unidadMedida, int stockMinimo, boolean activo) {
        this.id = id;
        this.sku = sku;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoriaId = categoriaId;
        this.unidadMedida = unidadMedida;
        this.stockMinimo = stockMinimo;
        this.activo = activo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Integer categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto)) return false;
        Producto producto = (Producto) o;
        return Objects.equals(sku, producto.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku);
    }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", sku='" + sku + "', nombre='" + nombre + "', activo=" + activo + '}';
    }
}
