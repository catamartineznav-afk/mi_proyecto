package cl.logitrack.core.model;

/**
 * Producto almacenado y su ubicación asociada (RF-01).
 */
public class Producto {
    private Integer id;
    private String sku;
    private String nombre;
    private String descripcion;
    private int stock;
    private Integer ubicacionId;

    public Producto() { }

    public Producto(String sku, String nombre, String descripcion, int stock, Integer ubicacionId) {
        this.sku = sku;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.stock = stock;
        this.ubicacionId = ubicacionId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public Integer getUbicacionId() { return ubicacionId; }
    public void setUbicacionId(Integer ubicacionId) { this.ubicacionId = ubicacionId; }

    @Override
    public String toString() {
        return sku + " · " + nombre + " (stock=" + stock + ")";
    }
}
