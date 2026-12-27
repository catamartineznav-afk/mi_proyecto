package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.UbicacionDao;
import cl.logitrack.inventario.data.memoria.InMemoryUbicacionDao;
import cl.logitrack.inventario.model.Ubicacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias de {@link UbicacionService} (RF-01).
 */
@DisplayName("UbicacionService - gestion de ubicaciones")
class UbicacionServiceTest {

    private UbicacionDao dao;
    private UbicacionService servicio;

    @BeforeEach
    void preparar() {
        dao = new InMemoryUbicacionDao();
        servicio = new UbicacionService(dao);
    }

    private Ubicacion nueva(String codigo) {
        Ubicacion u = new Ubicacion();
        u.setCodigo(codigo);
        u.setDescripcion("Ubicacion de prueba");
        u.setZona("Zona A");
        u.setCapacidad(50);
        return u;
    }

    @Test
    @DisplayName("Crea una ubicacion y le asigna id")
    void crear() {
        Ubicacion creada = servicio.crear(nueva("A-01"));
        assertNotNull(creada.getId());
        assertEquals(1, servicio.listar().size());
    }

    @Test
    @DisplayName("Rechaza codigo duplicado")
    void codigoDuplicado() {
        servicio.crear(nueva("A-01"));
        assertThrows(ServiceException.class, () -> servicio.crear(nueva("A-01")));
    }

    @Test
    @DisplayName("Normaliza el codigo a mayusculas")
    void normalizaCodigo() {
        Ubicacion creada = servicio.crear(nueva("b-02"));
        assertEquals("B-02", creada.getCodigo());
    }
}
