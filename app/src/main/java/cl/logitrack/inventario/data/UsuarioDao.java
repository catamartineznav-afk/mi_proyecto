package cl.logitrack.inventario.data;

import cl.logitrack.inventario.model.Usuario;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para {@link Usuario} (RF-02).
 */
public interface UsuarioDao {

    Usuario crear(Usuario usuario);

    void actualizar(Usuario usuario);

    void eliminarLogico(int id);

    Optional<Usuario> buscarPorId(int id);

    Optional<Usuario> buscarPorUsername(String username);

    List<Usuario> listarActivos();
}
