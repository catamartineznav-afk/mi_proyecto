package cl.logitrack.inventario.validation;

import cl.logitrack.inventario.model.Usuario;

/**
 * Validador de reglas de negocio para {@link Usuario} (RF-02).
 *
 * <p>Valida los datos del usuario y, por separado, la contrasena en claro al
 * momento de crearla o cambiarla (antes de calcular su hash).</p>
 */
public final class UsuarioValidator {

    private static final int LARGO_MINIMO_USERNAME = 4;
    private static final int LARGO_MINIMO_PASSWORD = 6;

    private UsuarioValidator() {
    }

    /**
     * Valida los datos del usuario (sin incluir la contrasena en claro).
     *
     * @param usuario usuario a validar.
     * @throws ValidationException si alguna regla no se cumple.
     */
    public static void validar(Usuario usuario) {
        if (usuario == null) {
            throw new ValidationException("El usuario no puede ser nulo");
        }
        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
            throw new ValidationException("El nombre del usuario es obligatorio");
        }
        if (usuario.getUsername() == null || usuario.getUsername().trim().length() < LARGO_MINIMO_USERNAME) {
            throw new ValidationException(
                    "El nombre de usuario debe tener al menos " + LARGO_MINIMO_USERNAME + " caracteres");
        }
        if (usuario.getUsername().contains(" ")) {
            throw new ValidationException("El nombre de usuario no puede contener espacios");
        }
        if (usuario.getRol() == null) {
            throw new ValidationException("Debe asignar un rol al usuario");
        }
    }

    /**
     * Valida una contrasena en texto plano antes de calcular su hash.
     *
     * @param passwordPlano contrasena ingresada por el usuario.
     * @throws ValidationException si no cumple el largo minimo.
     */
    public static void validarPassword(String passwordPlano) {
        if (passwordPlano == null || passwordPlano.length() < LARGO_MINIMO_PASSWORD) {
            throw new ValidationException(
                    "La contrasena debe tener al menos " + LARGO_MINIMO_PASSWORD + " caracteres");
        }
    }
}
