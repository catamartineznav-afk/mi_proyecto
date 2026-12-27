package cl.logitrack.inventario.data.mysql;

import cl.logitrack.inventario.data.DataAccessException;
import cl.logitrack.inventario.data.ExistenciaDao;
import cl.logitrack.inventario.model.Existencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC/MySQL de {@link ExistenciaDao} (RF-01).
 */
public class MySqlExistenciaDao implements ExistenciaDao {

    private final ConexionMySql conexion;

    public MySqlExistenciaDao(ConexionMySql conexion) {
        this.conexion = conexion;
    }

    @Override
    public Existencia crear(Existencia e) {
        String sql = "INSERT INTO existencia (producto_id, ubicacion_id, cantidad) VALUES (?,?,?)";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getProductoId());
            ps.setInt(2, e.getUbicacionId());
            ps.setInt(3, e.getCantidad());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    e.setId(keys.getInt(1));
                }
            }
            return e;
        } catch (SQLException ex) {
            throw new DataAccessException("Error al crear existencia", ex);
        }
    }

    @Override
    public void actualizar(Existencia e) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("UPDATE existencia SET cantidad=? WHERE id=?")) {
            ps.setInt(1, e.getCantidad());
            ps.setInt(2, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Error al actualizar existencia", ex);
        }
    }

    @Override
    public Optional<Existencia> buscar(int productoId, int ubicacionId) {
        String sql = "SELECT * FROM existencia WHERE producto_id=? AND ubicacion_id=?";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            ps.setInt(2, ubicacionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Error al consultar existencia", ex);
        }
    }

    @Override
    public List<Existencia> listarPorProducto(int productoId) {
        return listar("SELECT * FROM existencia WHERE producto_id=?", productoId);
    }

    @Override
    public List<Existencia> listarPorUbicacion(int ubicacionId) {
        return listar("SELECT * FROM existencia WHERE ubicacion_id=?", ubicacionId);
    }

    private List<Existencia> listar(String sql, int parametro) {
        List<Existencia> lista = new ArrayList<>();
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException ex) {
            throw new DataAccessException("Error al listar existencias", ex);
        }
    }

    private Existencia mapear(ResultSet rs) throws SQLException {
        return new Existencia(
                rs.getInt("id"),
                rs.getInt("producto_id"),
                rs.getInt("ubicacion_id"),
                rs.getInt("cantidad"));
    }
}
