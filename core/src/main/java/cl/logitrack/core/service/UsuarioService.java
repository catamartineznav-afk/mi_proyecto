package cl.logitrack.core.service;

import cl.logitrack.core.exception.AccesoDenegadoException;
import cl.logitrack.core.exception.DuplicadoException;
import cl.logitrack.core.exception.NoEncontradoException;
import cl.logitrack.core.exception.ValidationException;
import cl.logitrack.core.model.Usuario;
import cl.logitrack.core.repository.UsuarioRepository;
import cl.logitrack.core.util.PasswordHasher;
import cl.logitrack.core.util.Validaciones;

import java.util.List;
import java.util.Optional;

/**
 * Casos de uso de usuarios y accesos (RF-02).
 * Toda operación de gestión exige que el actor posea el permiso
 * {@code GESTION_USUARIOS}; de lo contrario se lanza
 * {@link AccesoDenegadoException} ("permisos insuficientes").
 */
public class UsuarioService {

    public static final String PERMISO_GESTION_USUARIOS = "GESTION_USUARIOS";

    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    /**
     * Registra un usuario. El {@code actor} debe tener permiso de gestión.
     *
     * @throws AccesoDenegadoException permisos insuficientes
     * @throws ValidationException     datos inválidos
     * @throws DuplicadoException      username ya existente
     */
    public Usuario registrar(Usuario actor, Usuario nuevo, String passwordPlano) {
        exigirGestionUsuarios(actor);
        validarDatos(nuevo);
        Validaciones.largoMinimo(passwordPlano, 8, "contraseña");

        if (usuarios.buscarPorUsername(nuevo.getUsername()).isPresent()) {
            throw new DuplicadoException("Ya existe un usuario '" + nuevo.getUsername() + "'.");
        }
        nuevo.setPasswordHash(PasswordHasher.hash(passwordPlano));
        nuevo.setActivo(true);
        return usuarios.insertar(nuevo);
    }

    /**
     * Deshabilita un acceso sin eliminar el registro: conserva la trazabilidad
     * exigida por el requerimiento (flujo alterno RF-02).
     */
    public Usuario deshabilitar(Usuario actor, String username) {
        exigirGestionUsuarios(actor);
        Usuario u = usuarios.buscarPorUsername(username)
            .orElseThrow(() -> new NoEncontradoException("Usuario no encontrado: " + username));
        u.setActivo(false);
        usuarios.actualizar(u);
        return u;
    }

    /** Cambia el rol (perfil de acceso) de un usuario existente. */
    public Usuario cambiarRol(Usuario actor, String username, int nuevoRolId) {
        exigirGestionUsuarios(actor);
        Usuario u = usuarios.buscarPorUsername(username)
            .orElseThrow(() -> new NoEncontradoException("Usuario no encontrado: " + username));
        u.setRolId(nuevoRolId);
        usuarios.actualizar(u);
        return u;
    }

    /**
     * Autentica a un usuario. Devuelve el usuario si las credenciales son
     * válidas y su acceso está activo; de lo contrario, vacío.
     */
    public Optional<Usuario> autenticar(String username, String passwordPlano) {
        Optional<Usuario> encontrado = usuarios.buscarPorUsername(username);
        if (encontrado.isEmpty()) {
            return Optional.empty();
        }
        Usuario u = encontrado.get();
        if (!u.isActivo()) {
            return Optional.empty();
        }
        return PasswordHasher.verificar(passwordPlano, u.getPasswordHash())
            ? Optional.of(u)
            : Optional.empty();
    }

    public List<Usuario> listar() {
        return usuarios.listar();
    }

    // --- Apoyo ---------------------------------------------------------------

    private void exigirGestionUsuarios(Usuario actor) {
        if (actor == null || actor.getRolId() == null) {
            throw new AccesoDenegadoException("Se requiere un usuario autenticado.");
        }
        if (!usuarios.permisosDeRol(actor.getRolId()).contains(PERMISO_GESTION_USUARIOS)) {
            throw new AccesoDenegadoException(
                "Permisos insuficientes para gestionar usuarios.");
        }
    }

    private void validarDatos(Usuario u) {
        Validaciones.requiereTexto(u.getUsername(), "username");
        Validaciones.requiereTexto(u.getNombre(), "nombre");
        Validaciones.largoMaximo(u.getUsername(), 40, "username");
        Validaciones.largoMaximo(u.getNombre(), 80, "nombre");
        if (u.getRolId() == null) {
            throw new ValidationException("El usuario debe tener un rol asignado.");
        }
    }
}
