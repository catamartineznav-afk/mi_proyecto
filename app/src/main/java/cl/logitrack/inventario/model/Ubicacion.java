package cl.logitrack.inventario.model;

import java.util.Objects;

/**
 * Ubicacion fisica dentro de un centro de distribucion (RF-01).
 *
 * <p>Representa un espacio de almacenamiento identificado por un {@code codigo}
 * unico (por ejemplo, "A-01-03" para pasillo A, rack 01, nivel 03). La
 * {@code capacidad} expresa el maximo de unidades que puede alojar.</p>
 */
public class Ubicacion {

    private Integer id;
    private String codigo;
    private String descripcion;
    private String zona;
    private int capacidad;
    private boolean activo;

    public Ubicacion() {
        this.activo = true;
    }

    public Ubicacion(Integer id, String codigo, String descripcion, String zona, int capacidad, boolean activo) {
        this.id = id;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.zona = zona;
        this.capacidad = capacidad;
        this.activo = activo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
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
        if (!(o instanceof Ubicacion)) return false;
        Ubicacion that = (Ubicacion) o;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return "Ubicacion{id=" + id + ", codigo='" + codigo + "', zona='" + zona + "', capacidad=" + capacidad + '}';
    }
}
