package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.UsuarioDao;
import cl.logitrack.inventario.model.Usuario;
import cl.logitrack.inventario.security.PasswordHasher;

import java.util.Optional;

/**
 * Servicio de autenticacion y control de acceso (RF-02).
 *
 * <p>Verifica credenciales contra el hash almacenado y valida que el usuario
 * este activo. No expone informacion que permita distinguir entre "usuario
 * inexistente" y "contrasena incorrecta" al llamador final.</p>
 */
public class AutenticacionService {

    private final UsuarioDao usuarioDao;

    public AutenticacionService(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    /**
     * Autentica a un usuario por nombre de usuario y contrasena.
     *
     * @param username nombre de usuario.
     * @param passwordPlano contrasena en texto plano.
     * @return el usuario autenticado.
     * @throws ServiceException si las credenciales son invalidas o el usuario esta inactivo.
     */
    public Usuario autenticar(String username, String passwordPlano) {
        if (username == null || username.trim().isEmpty()
                || passwordPlano == null || passwordPlano.isEmpty()) {
            throw new ServiceException("Debe ingresar usuario y contrasena");
        }
        Optional<Usuario> encontrado = usuarioDao.buscarPorUsername(username.trim());
        if (encontrado.isEmpty()) {
            throw new ServiceException("Credenciales invalidas");
        }
        Usuario usuario = encontrado.get();
        if (!usuario.isActivo()) {
            throw new ServiceException("El usuario se encuentra deshabilitado");
        }
        if (!PasswordHasher.verificar(passwordPlano, usuario.getPasswordHash())) {
            throw new ServiceException("Credenciales invalidas");
        }
        return usuario;
    }
}
