package cl.logitrack.core.repository;

import cl.logitrack.core.db.Database;
import cl.logitrack.core.exception.PersistenciaException;
import cl.logitrack.core.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Acceso a datos de usuarios y de sus permisos efectivos (RF-02).
 */
public class UsuarioRepository {

    private final Database db;

    public UsuarioRepository(Database db) {
        this.db = db;
    }

    public Usuario insertar(Usuario u) {
        String sql = "INSERT INTO usuario (username, nombre, password_hash, activo, rol_id) VALUES (?,?,?,?,?)";
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getPasswordHash());
            ps.setBoolean(4, u.isActivo());
            ps.setInt(5, u.getRolId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getInt(1));
                }
            }
            return u;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar usuario", e);
        }
    }

    public void actualizar(Usuario u) {
        String sql = "UPDATE usuario SET nombre=?, activo=?, rol_id=?, "
                   + "actualizado_en=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setBoolean(2, u.isActivo());
            ps.setInt(3, u.getRolId());
            ps.setInt(4, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar usuario", e);
        }
    }

    public Optional<Usuario> buscarPorUsername(String username) {
        String sql = "SELECT id, username, nombre, password_hash, activo, rol_id FROM usuario WHERE username = ?";
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar usuario", e);
        }
    }

    public List<Usuario> listar() {
        String sql = "SELECT id, username, nombre, password_hash, activo, rol_id FROM usuario ORDER BY username";
        List<Usuario> out = new ArrayList<>();
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(mapear(rs));
            }
            return out;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar usuarios", e);
        }
    }

    /** Devuelve los códigos de permiso asociados al rol indicado. */
    public Set<String> permisosDeRol(int rolId) {
        String sql = "SELECT pe.codigo FROM rol_permiso rp "
                   + "JOIN permiso pe ON pe.id = rp.permiso_id WHERE rp.rol_id = ?";
        Set<String> out = new HashSet<>();
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, rolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getString(1));
                }
            }
            return out;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener permisos del rol", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setNombre(rs.getString("nombre"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setActivo(rs.getBoolean("activo"));
        u.setRolId(rs.getInt("rol_id"));
        return u;
    }
}
