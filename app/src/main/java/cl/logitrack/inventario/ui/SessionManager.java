package cl.logitrack.inventario.ui;

import cl.logitrack.inventario.model.Usuario;

/**
 * Mantiene el usuario autenticado durante la sesion de la aplicacion (RF-02).
 */
public class SessionManager {

    private Usuario usuarioActual;

    public void iniciarSesion(Usuario usuario) {
        this.usuarioActual = usuario;
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
    }

    public boolean haySesion() {
        return usuarioActual != null;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    /** @return id del usuario actual o 0 si no hay sesion. */
    public int idUsuarioActual() {
        return usuarioActual == null || usuarioActual.getId() == null ? 0 : usuarioActual.getId();
    }
}
