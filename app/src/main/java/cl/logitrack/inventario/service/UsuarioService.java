package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.UsuarioDao;
import cl.logitrack.inventario.model.Rol;
import cl.logitrack.inventario.model.Usuario;
import cl.logitrack.inventario.security.PasswordHasher;
import cl.logitrack.inventario.validation.UsuarioValidator;

import java.util.List;

/**
 * Servicio de gestion de usuarios y accesos (RF-02).
 *
 * <p>Valida los datos, verifica unicidad del nombre de usuario y transforma la
 * contrasena en claro a su hash antes de persistirla.</p>
 */
public class UsuarioService {

    private final UsuarioDao usuarioDao;

    public UsuarioService(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    /**
     * Crea un usuario con su contrasena en claro (que se almacena como hash).
     *
     * @param nombre nombre de la persona.
     * @param username identificador de acceso (unico).
     * @param passwordPlano contrasena en texto plano.
     * @param rol rol asignado.
     * @return usuario creado con id asignado.
     * @throws cl.logitrack.inventario.validation.ValidationException si los datos no son validos.
     * @throws ServiceException si el nombre de usuario ya existe.
     */
    public Usuario crear(String nombre, String username, String passwordPlano, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre == null ? null : nombre.trim());
        usuario.setUsername(username == null ? null : username.trim());
        usuario.setRol(rol);
        usuario.setActivo(true);

        UsuarioValidator.validar(usuario);
        UsuarioValidator.validarPassword(passwordPlano);

        if (usuarioDao.buscarPorUsername(usuario.getUsername()).isPresent()) {
            throw new ServiceException("Ya existe un usuario con el nombre '" + usuario.getUsername() + "'");
        }

        usuario.setPasswordHash(PasswordHasher.hash(passwordPlano));
        return usuarioDao.crear(usuario);
    }

    /**
     * Cambia la contrasena de un usuario existente.
     */
    public void cambiarPassword(int usuarioId, String nuevaPasswordPlano) {
        Usuario usuario = usuarioDao.buscarPorId(usuarioId)
                .orElseThrow(() -> new ServiceException("Usuario inexistente"));
        UsuarioValidator.validarPassword(nuevaPasswordPlano);
        usuario.setPasswordHash(PasswordHasher.hash(nuevaPasswordPlano));
        usuarioDao.actualizar(usuario);
    }

    /**
     * Deshabilita (baja logica) un usuario.
     */
    public void deshabilitar(int usuarioId) {
        usuarioDao.eliminarLogico(usuarioId);
    }

    public List<Usuario> listar() {
        return usuarioDao.listarActivos();
    }
}
