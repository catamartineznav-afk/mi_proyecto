package cl.logitrack.core.service;

import cl.logitrack.core.TestBaseDatos;
import cl.logitrack.core.db.Database;
import cl.logitrack.core.exception.AccesoDenegadoException;
import cl.logitrack.core.exception.DuplicadoException;
import cl.logitrack.core.exception.ValidationException;
import cl.logitrack.core.model.Usuario;
import cl.logitrack.core.repository.UsuarioRepository;
import cl.logitrack.core.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias del requerimiento RF-02 (usuarios y accesos).
 * Rol 1 = ADMINISTRADOR (permiso GESTION_USUARIOS); Rol 2 = ENCARGADO (sin él).
 */
class UsuarioServiceTest {

    private static final int ROL_ADMIN = 1;
    private static final int ROL_ENCARGADO = 2;

    private UsuarioService service;
    private UsuarioRepository repo;
    private Usuario admin;       // actor con permisos
    private Usuario encargado;   // actor sin permiso de gestión

    @BeforeEach
    void preparar() {
        Database db = TestBaseDatos.nueva();
        repo = new UsuarioRepository(db);
        service = new UsuarioService(repo);

        admin = new Usuario("admin", "Administrador", ROL_ADMIN);
        admin.setPasswordHash(PasswordHasher.hash("Admin123"));
        repo.insertar(admin);

        encargado = new Usuario("bodega", "Encargado", ROL_ENCARGADO);
        encargado.setPasswordHash(PasswordHasher.hash("Bodega123"));
        repo.insertar(encargado);
    }

    @Test
    @DisplayName("PU-10 Admin registra un usuario válido")
    void registrarUsuarioValido() {
        Usuario nuevo = new Usuario("jperez", "Juan Pérez", ROL_ENCARGADO);
        Usuario creado = service.registrar(admin, nuevo, "Clave2026");

        assertNotNull(creado.getId());
        assertTrue(creado.isActivo());
        assertNotEquals("Clave2026", creado.getPasswordHash(), "La contraseña debe almacenarse con hash");
    }

    @Test
    @DisplayName("PU-11 Permisos insuficientes lanza AccesoDenegadoException")
    void registrarSinPermisos() {
        Usuario nuevo = new Usuario("otro", "Otro", ROL_ENCARGADO);
        assertThrows(AccesoDenegadoException.class,
            () -> service.registrar(encargado, nuevo, "Clave2026"));
    }

    @Test
    @DisplayName("PU-12 Username duplicado lanza DuplicadoException")
    void registrarUsernameDuplicado() {
        assertThrows(DuplicadoException.class,
            () -> service.registrar(admin, new Usuario("admin", "Dup", ROL_ADMIN), "Clave2026"));
    }

    @Test
    @DisplayName("PU-13 Datos inválidos: contraseña corta lanza ValidationException")
    void registrarPasswordCorta() {
        Usuario nuevo = new Usuario("corta", "Clave Corta", ROL_ENCARGADO);
        assertThrows(ValidationException.class,
            () -> service.registrar(admin, nuevo, "123"));
    }

    @Test
    @DisplayName("PU-14 Datos inválidos: username vacío lanza ValidationException")
    void registrarUsernameVacio() {
        Usuario nuevo = new Usuario("  ", "Sin Username", ROL_ENCARGADO);
        assertThrows(ValidationException.class,
            () -> service.registrar(admin, nuevo, "Clave2026"));
    }

    @Test
    @DisplayName("PU-15 Autenticación con credenciales válidas")
    void autenticarValido() {
        Optional<Usuario> r = service.autenticar("admin", "Admin123");
        assertTrue(r.isPresent());
        assertEquals("admin", r.get().getUsername());
    }

    @Test
    @DisplayName("PU-16 Autenticación con contraseña incorrecta falla")
    void autenticarPasswordIncorrecta() {
        assertTrue(service.autenticar("admin", "incorrecta").isEmpty());
    }

    @Test
    @DisplayName("PU-17 Deshabilitar conserva el registro (trazabilidad) e impide login")
    void deshabilitarUsuario() {
        service.registrar(admin, new Usuario("temp", "Temporal", ROL_ENCARGADO), "Clave2026");

        Usuario deshabilitado = service.deshabilitar(admin, "temp");
        assertFalse(deshabilitado.isActivo());

        // El registro sigue existiendo en la base (trazabilidad)
        assertTrue(repo.buscarPorUsername("temp").isPresent());
        // Pero ya no puede autenticarse
        assertTrue(service.autenticar("temp", "Clave2026").isEmpty());
    }

    @Test
    @DisplayName("PU-18 Cambiar rol actualiza el perfil de acceso")
    void cambiarRol() {
        service.registrar(admin, new Usuario("ana", "Ana", ROL_ENCARGADO), "Clave2026");
        Usuario u = service.cambiarRol(admin, "ana", ROL_ADMIN);
        assertEquals(ROL_ADMIN, u.getRolId());
    }
}
