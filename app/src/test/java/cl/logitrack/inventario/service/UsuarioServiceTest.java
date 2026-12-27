package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.UsuarioDao;
import cl.logitrack.inventario.data.memoria.InMemoryUsuarioDao;
import cl.logitrack.inventario.model.Rol;
import cl.logitrack.inventario.model.Usuario;
import cl.logitrack.inventario.security.PasswordHasher;
import cl.logitrack.inventario.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de {@link UsuarioService} (RF-02).
 */
@DisplayName("UsuarioService - gestion de usuarios y accesos")
class UsuarioServiceTest {

    private UsuarioDao dao;
    private UsuarioService servicio;

    @BeforeEach
    void preparar() {
        dao = new InMemoryUsuarioDao();
        servicio = new UsuarioService(dao);
    }

    @Test
    @DisplayName("Crea un usuario almacenando la contrasena como hash, no en texto plano")
    void crearGuardaHash() {
        Usuario creado = servicio.crear("Ana Perez", "aperez", "clave123", Rol.OPERADOR);
        assertNotNull(creado.getId());
        assertNotNull(creado.getPasswordHash());
        assertNotEquals("clave123", creado.getPasswordHash());
        assertTrue(PasswordHasher.verificar("clave123", creado.getPasswordHash()));
    }

    @Test
    @DisplayName("Rechaza nombre de usuario duplicado")
    void usernameDuplicado() {
        servicio.crear("Ana Perez", "aperez", "clave123", Rol.OPERADOR);
        assertThrows(ServiceException.class,
                () -> servicio.crear("Otra Ana", "aperez", "clave456", Rol.ADMINISTRADOR));
    }

    @Test
    @DisplayName("Rechaza contrasena demasiado corta")
    void passwordCorta() {
        assertThrows(ValidationException.class,
                () -> servicio.crear("Ana Perez", "aperez", "123", Rol.OPERADOR));
    }

    @Test
    @DisplayName("Rechaza usuario sin rol")
    void sinRol() {
        assertThrows(ValidationException.class,
                () -> servicio.crear("Ana Perez", "aperez", "clave123", null));
    }

    @Test
    @DisplayName("Deshabilita (baja logica) un usuario")
    void deshabilitar() {
        Usuario creado = servicio.crear("Ana Perez", "aperez", "clave123", Rol.OPERADOR);
        servicio.deshabilitar(creado.getId());
        assertTrue(servicio.listar().isEmpty());
        assertFalse(dao.buscarPorId(creado.getId()).orElseThrow().isActivo());
    }
}
