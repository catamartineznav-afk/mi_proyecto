package cl.logitrack.inventario.service;

import cl.logitrack.inventario.data.UbicacionDao;
import cl.logitrack.inventario.model.Ubicacion;
import cl.logitrack.inventario.validation.UbicacionValidator;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de gestion de ubicaciones de almacenamiento (RF-01).
 */
public class UbicacionService {

    private final UbicacionDao ubicacionDao;

    public UbicacionService(UbicacionDao ubicacionDao) {
        this.ubicacionDao = ubicacionDao;
    }

    /**
     * Crea una ubicacion verificando que el codigo sea unico.
     *
     * @throws ServiceException si el codigo ya existe.
     */
    public Ubicacion crear(Ubicacion ubicacion) {
        normalizar(ubicacion);
        UbicacionValidator.validar(ubicacion);
        if (ubicacionDao.buscarPorCodigo(ubicacion.getCodigo()).isPresent()) {
            throw new ServiceException("Ya existe una ubicacion con el codigo '" + ubicacion.getCodigo() + "'");
        }
        return ubicacionDao.crear(ubicacion);
    }

    public void actualizar(Ubicacion ubicacion) {
        if (ubicacion.getId() == null) {
            throw new ServiceException("La ubicacion a actualizar debe tener id");
        }
        normalizar(ubicacion);
        UbicacionValidator.validar(ubicacion);
        Optional<Ubicacion> conMismoCodigo = ubicacionDao.buscarPorCodigo(ubicacion.getCodigo());
        if (conMismoCodigo.isPresent() && !conMismoCodigo.get().getId().equals(ubicacion.getId())) {
            throw new ServiceException("El codigo '" + ubicacion.getCodigo() + "' pertenece a otra ubicacion");
        }
        ubicacionDao.actualizar(ubicacion);
    }

    public void eliminar(int id) {
        ubicacionDao.eliminarLogico(id);
    }

    public Optional<Ubicacion> buscarPorId(int id) {
        return ubicacionDao.buscarPorId(id);
    }

    public List<Ubicacion> listar() {
        return ubicacionDao.listarActivas();
    }

    private void normalizar(Ubicacion ubicacion) {
        if (ubicacion != null && ubicacion.getCodigo() != null) {
            ubicacion.setCodigo(ubicacion.getCodigo().trim().toUpperCase());
        }
    }
}
