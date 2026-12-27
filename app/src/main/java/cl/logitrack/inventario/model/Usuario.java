package cl.logitrack.inventario.model;

import java.util.Objects;

/**
 * Usuario del sistema de gestion de inventario (RF-02: usuarios y accesos).
 *
 * <p>La contrasena nunca se almacena en texto plano: se guarda unicamente su
 * resumen (hash) calculado por {@code PasswordHasher}. El campo {@code activo}
 * permite deshabilitar un acceso sin eliminar el registro (baja logica).</p>
 */
public class Usuario {

    private Integer id;
    private String nombre;
    private String username;
    private String passwordHash;
    private Rol rol;
    private boolean activo;

    public Usuario() {
        this.activo = true;
    }

    public Usuario(Integer id, String nombre, String username, String passwordHash, Rol rol, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.username = username;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.activo = activo;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Indica si el usuario tiene permisos de administracion.
     *
     * @return {@code true} si el rol es {@link Rol#ADMINISTRADOR}.
     */
    public boolean esAdministrador() {
        return rol == Rol.ADMINISTRADOR;
    }

    /**
     * Indica si el usuario puede gestionar el catalogo (productos/ubicaciones).
     *
     * @return {@code true} para administrador y encargado de inventario.
     */
    public boolean puedeGestionarCatalogo() {
        return rol == Rol.ADMINISTRADOR || rol == Rol.ENCARGADO_INVENTARIO;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario)) return false;
        Usuario usuario = (Usuario) o;
        return Objects.equals(username, usuario.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", username='" + username + "', rol=" + rol + ", activo=" + activo + '}';
    }
}
