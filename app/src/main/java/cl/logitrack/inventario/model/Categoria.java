package cl.logitrack.inventario.model;

import java.util.Objects;

/**
 * Categoria de producto (normalizacion del catalogo, RF-01).
 *
 * <p>Separar la categoria en su propia entidad evita repetir el nombre de la
 * categoria en cada producto y mantiene el modelo en tercera forma normal.</p>
 */
public class Categoria {

    private Integer id;
    private String nombre;

    public Categoria() {
    }

    public Categoria(Integer id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categoria)) return false;
        Categoria that = (Categoria) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre == null ? "Categoria{id=" + id + '}' : nombre;
    }
}
