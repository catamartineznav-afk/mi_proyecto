package cl.logitrack.inventario.validation;

import cl.logitrack.inventario.model.Rol;
import cl.logitrack.inventario.model.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias de {@link UsuarioValidator} (RF-02).
 */
@DisplayName("UsuarioValidator - reglas de validacion de usuario")
class UsuarioValidatorTest {

    private Usuario usuarioValido() {
        Usuario u = new Usuario();
        u.setNombre("Ana Perez");
        u.setUsername("aperez");
        u.setRol(Rol.OPERADOR);
        return u;
    }

    @Test
    @DisplayName("Un usuario con datos correctos no lanza excepcion")
    void usuarioValido_ok() {
        assertDoesNotThrow(() -> UsuarioValidator.validar(usuarioValido()));
    }

    @Test
    @DisplayName("Rechaza username demasiado corto")
    void usernameCorto() {
        Usuario u = usuarioValido();
        u.setUsername("ab");
        assertThrows(ValidationException.class, () -> UsuarioValidator.validar(u));
    }

    @Test
    @DisplayName("Rechaza username con espacios")
    void usernameConEspacios() {
        Usuario u = usuarioValido();
        u.setUsername("ana perez");
        assertThrows(ValidationException.class, () -> UsuarioValidator.validar(u));
    }

    @Test
    @DisplayName("Rechaza usuario sin rol")
    void sinRol() {
        Usuario u = usuarioValido();
        u.setRol(null);
        assertThrows(ValidationException.class, () -> UsuarioValidator.validar(u));
    }

    @Test
    @DisplayName("Rechaza contrasena menor al largo minimo")
    void passwordCorta() {
        assertThrows(ValidationException.class, () -> UsuarioValidator.validarPassword("123"));
    }

    @Test
    @DisplayName("Acepta contrasena con largo suficiente")
    void passwordValida() {
        assertDoesNotThrow(() -> UsuarioValidator.validarPassword("clave123"));
    }
}
