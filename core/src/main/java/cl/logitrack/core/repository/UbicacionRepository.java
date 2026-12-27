package cl.logitrack.core.repository;

import cl.logitrack.core.db.Database;
import cl.logitrack.core.exception.PersistenciaException;
import cl.logitrack.core.model.Ubicacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de la tabla {@code ubicacion} (RF-01).
 */
public class UbicacionRepository {

    private final Database db;

    public UbicacionRepository(Database db) {
        this.db = db;
    }

    public Ubicacion insertar(Ubicacion u) {
        String sql = "INSERT INTO ubicacion (codigo, descripcion, capacidad, activo) VALUES (?,?,?,?)";
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getCodigo());
            ps.setString(2, u.getDescripcion());
            ps.setInt(3, u.getCapacidad());
            ps.setBoolean(4, u.isActivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getInt(1));
                }
            }
            return u;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar ubicación", e);
        }
    }

    public Optional<Ubicacion> buscarPorId(int id) {
        String sql = "SELECT id, codigo, descripcion, capacidad, activo FROM ubicacion WHERE id = ?";
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar ubicación", e);
        }
    }

    public Optional<Ubicacion> buscarPorCodigo(String codigo) {
        String sql = "SELECT id, codigo, descripcion, capacidad, activo FROM ubicacion WHERE codigo = ?";
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar ubicación por código", e);
        }
    }

    public boolean existe(int id) {
        return buscarPorId(id).isPresent();
    }

    public List<Ubicacion> listar() {
        String sql = "SELECT id, codigo, descripcion, capacidad, activo FROM ubicacion ORDER BY codigo";
        List<Ubicacion> out = new ArrayList<>();
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(mapear(rs));
            }
            return out;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar ubicaciones", e);
        }
    }

    private Ubicacion mapear(ResultSet rs) throws SQLException {
        Ubicacion u = new Ubicacion();
        u.setId(rs.getInt("id"));
        u.setCodigo(rs.getString("codigo"));
        u.setDescripcion(rs.getString("descripcion"));
        u.setCapacidad(rs.getInt("capacidad"));
        u.setActivo(rs.getBoolean("activo"));
        return u;
    }
}
