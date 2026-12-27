package cl.logitrack.inventario.data.mysql;

import cl.logitrack.inventario.data.DataAccessException;
import cl.logitrack.inventario.data.UsuarioDao;
import cl.logitrack.inventario.model.Rol;
import cl.logitrack.inventario.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC/MySQL de {@link UsuarioDao} (RF-02).
 */
public class MySqlUsuarioDao implements UsuarioDao {

    private final ConexionMySql conexion;

    public MySqlUsuarioDao(ConexionMySql conexion) {
        this.conexion = conexion;
    }

    @Override
    public Usuario crear(Usuario u) {
        String sql = "INSERT INTO usuario (nombre, username, password_hash, rol, activo) VALUES (?,?,?,?,?)";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getRol().name());
            ps.setBoolean(5, u.isActivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setId(keys.getInt(1));
                }
            }
            return u;
        } catch (SQLException e) {
            throw new DataAccessException("Error al crear usuario", e);
        }
    }

    @Override
    public void actualizar(Usuario u) {
        String sql = "UPDATE usuario SET nombre=?, username=?, password_hash=?, rol=?, activo=? WHERE id=?";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getRol().name());
            ps.setBoolean(5, u.isActivo());
            ps.setInt(6, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar usuario", e);
        }
    }

    @Override
    public void eliminarLogico(int id) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("UPDATE usuario SET activo=0 WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al eliminar usuario", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM usuario WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al consultar usuario", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM usuario WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al consultar usuario", e);
        }
    }

    @Override
    public List<Usuario> listarActivos() {
        List<Usuario> lista = new ArrayList<>();
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM usuario WHERE activo=1 ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DataAccessException("Error al listar usuarios", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("username"),
                rs.getString("password_hash"),
                Rol.desde(rs.getString("rol")),
                rs.getBoolean("activo"));
    }
}
