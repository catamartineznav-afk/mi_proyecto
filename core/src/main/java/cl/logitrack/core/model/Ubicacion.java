package cl.logitrack.core.model;

/**
 * Ubicación física dentro de un centro de distribución (RF-01).
 */
public class Ubicacion {
    private Integer id;
    private String codigo;
    private String descripcion;
    private int capacidad;
    private boolean activo = true;

    public Ubicacion() { }

    public Ubicacion(String codigo, String descripcion, int capacidad) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.capacidad = capacidad;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return codigo + " - " + descripcion;
    }
}
