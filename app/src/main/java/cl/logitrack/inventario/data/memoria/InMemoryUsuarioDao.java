package cl.logitrack.inventario.data.memoria;

import cl.logitrack.inventario.data.UsuarioDao;
import cl.logitrack.inventario.model.Usuario;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementacion en memoria de {@link UsuarioDao} para pruebas y demostracion.
 */
public class InMemoryUsuarioDao implements UsuarioDao {

    private final Map<Integer, Usuario> datos = new LinkedHashMap<>();
    private final AtomicInteger secuencia = new AtomicInteger(0);

    @Override
    public Usuario crear(Usuario usuario) {
        int id = secuencia.incrementAndGet();
        usuario.setId(id);
        datos.put(id, copiar(usuario));
        return usuario;
    }

    @Override
    public void actualizar(Usuario usuario) {
        if (usuario.getId() == null || !datos.containsKey(usuario.getId())) {
            throw new IllegalArgumentException("Usuario inexistente: " + usuario.getId());
        }
        datos.put(usuario.getId(), copiar(usuario));
    }

    @Override
    public void eliminarLogico(int id) {
        Usuario u = datos.get(id);
        if (u != null) {
            u.setActivo(false);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        Usuario u = datos.get(id);
        return u == null ? Optional.empty() : Optional.of(copiar(u));
    }

    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        return datos.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .map(this::copiar);
    }

    @Override
    public List<Usuario> listarActivos() {
        List<Usuario> resultado = new ArrayList<>();
        for (Usuario u : datos.values()) {
            if (u.isActivo()) {
                resultado.add(copiar(u));
            }
        }
        return resultado;
    }

    private Usuario copiar(Usuario u) {
        return new Usuario(u.getId(), u.getNombre(), u.getUsername(), u.getPasswordHash(),
                u.getRol(), u.isActivo());
    }
}
