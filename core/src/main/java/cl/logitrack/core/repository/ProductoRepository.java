package cl.logitrack.core.repository;

import cl.logitrack.core.db.Database;
import cl.logitrack.core.exception.PersistenciaException;
import cl.logitrack.core.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de la tabla {@code producto} (RF-01).
 */
public class ProductoRepository {

    private final Database db;

    public ProductoRepository(Database db) {
        this.db = db;
    }

    public Producto insertar(Producto p) {
        String sql = "INSERT INTO producto (sku, nombre, descripcion, stock, ubicacion_id) VALUES (?,?,?,?,?)";
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getSku());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getUbicacionId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
            return p;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar producto", e);
        }
    }

    public void actualizar(Producto p) {
        String sql = "UPDATE producto SET nombre=?, descripcion=?, stock=?, ubicacion_id=?, "
                   + "actualizado_en=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setInt(3, p.getStock());
            ps.setInt(4, p.getUbicacionId());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar producto", e);
        }
    }

    public Optional<Producto> buscarPorSku(String sku) {
        String sql = "SELECT id, sku, nombre, descripcion, stock, ubicacion_id FROM producto WHERE sku = ?";
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar producto", e);
        }
    }

    public List<Producto> listar() {
        return consultar("SELECT id, sku, nombre, descripcion, stock, ubicacion_id FROM producto ORDER BY nombre", null);
    }

    public List<Producto> listarPorUbicacion(int ubicacionId) {
        return consultar(
            "SELECT id, sku, nombre, descripcion, stock, ubicacion_id FROM producto WHERE ubicacion_id = ? ORDER BY nombre",
            ubicacionId);
    }

    private List<Producto> consultar(String sql, Integer param) {
        List<Producto> out = new ArrayList<>();
        try (Connection c = db.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(mapear(rs));
                }
            }
            return out;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar productos", e);
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setSku(rs.getString("sku"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setStock(rs.getInt("stock"));
        p.setUbicacionId(rs.getInt("ubicacion_id"));
        return p;
    }
}
