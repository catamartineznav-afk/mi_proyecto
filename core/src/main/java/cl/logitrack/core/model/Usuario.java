package cl.logitrack.core.model;

/**
 * Usuario y su acceso a la solución (RF-02).
 * El campo {@code activo} permite deshabilitar un acceso sin eliminar el
 * registro, conservando la trazabilidad exigida por el requerimiento.
 */
public class Usuario {
    private Integer id;
    private String username;
    private String nombre;
    private String passwordHash;
    private boolean activo = true;
    private Integer rolId;

    public Usuario() { }

    public Usuario(String username, String nombre, Integer rolId) {
        this.username = username;
        this.nombre = nombre;
        this.rolId = rolId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public Integer getRolId() { return rolId; }
    public void setRolId(Integer rolId) { this.rolId = rolId; }

    @Override
    public String toString() {
        return username + " (" + nombre + ")" + (activo ? "" : " [inactivo]");
    }
}
