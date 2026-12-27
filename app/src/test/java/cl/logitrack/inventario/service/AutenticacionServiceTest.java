package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.UsuarioDao;
import cl.logitrack.inventario.data.memoria.InMemoryUsuarioDao;
import cl.logitrack.inventario.model.Rol;
import cl.logitrack.inventario.model.Usuario;
import cl.logitrack.inventario.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias de {@link AutenticacionService} (RF-02).
 */
@DisplayName("AutenticacionService - inicio de sesion y control de acceso")
class AutenticacionServiceTest {

    private UsuarioDao usuarioDao;
    private AutenticacionService servicio;

    @BeforeEach
    void preparar() {
        usuarioDao = new InMemoryUsuarioDao();
        usuarioDao.crear(new Usuario(null, "Admin", "admin",
                PasswordHasher.hash("admin123"), Rol.ADMINISTRADOR, true));
        usuarioDao.crear(new Usuario(null, "Operador Baja", "opbaja",
                PasswordHasher.hash("clave123"), Rol.OPERADOR, false));
        servicio = new AutenticacionService(usuarioDao);
    }

    @Test
    @DisplayName("Autentica correctamente con credenciales validas")
    void loginExitoso() {
        Usuario u = servicio.autenticar("admin", "admin123");
        assertEquals("admin", u.getUsername());
        assertEquals(Rol.ADMINISTRADOR, u.getRol());
    }

    @Test
    @DisplayName("Rechaza contrasena incorrecta")
    void passwordIncorrecta() {
        ServiceException ex = assertThrows(ServiceException.class,
                () -> servicio.autenticar("admin", "incorrecta"));
        assertEquals("Credenciales invalidas", ex.getMessage());
    }

    @Test
    @DisplayName("Rechaza usuario inexistente")
    void usuarioInexistente() {
        assertThrows(ServiceException.class, () -> servicio.autenticar("noexiste", "clave123"));
    }

    @Test
    @DisplayName("Rechaza usuario deshabilitado")
    void usuarioDeshabilitado() {
        ServiceException ex = assertThrows(ServiceException.class,
                () -> servicio.autenticar("opbaja", "clave123"));
        assertEquals("El usuario se encuentra deshabilitado", ex.getMessage());
    }

    @Test
    @DisplayName("Rechaza credenciales vacias")
    void credencialesVacias() {
        assertThrows(ServiceException.class, () -> servicio.autenticar("", ""));
    }
}
