package cl.logitrack.inventario.data.mysql;

import cl.logitrack.inventario.data.DataAccessException;
import cl.logitrack.inventario.data.MovimientoDao;
import cl.logitrack.inventario.model.Movimiento;
import cl.logitrack.inventario.model.TipoMovimiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC/MySQL de {@link MovimientoDao} (trazabilidad, RF-01).
 */
public class MySqlMovimientoDao implements MovimientoDao {

    private final ConexionMySql conexion;

    public MySqlMovimientoDao(ConexionMySql conexion) {
        this.conexion = conexion;
    }

    @Override
    public Movimiento registrar(Movimiento m) {
        String sql = "INSERT INTO movimiento (producto_id, ubicacion_origen_id, ubicacion_destino_id, "
                + "tipo, cantidad, usuario_id, fecha) VALUES (?,?,?,?,?,?,?)";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getProductoId());
            if (m.getUbicacionOrigenId() == null) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, m.getUbicacionOrigenId());
            }
            if (m.getUbicacionDestinoId() == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, m.getUbicacionDestinoId());
            }
            ps.setString(4, m.getTipo().name());
            ps.setInt(5, m.getCantidad());
            ps.setInt(6, m.getUsuarioId());
            ps.setTimestamp(7, Timestamp.valueOf(m.getFecha()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getInt(1));
                }
            }
            return m;
        } catch (SQLException e) {
            throw new DataAccessException("Error al registrar movimiento", e);
        }
    }

    @Override
    public List<Movimiento> listarPorProducto(int productoId) {
        String sql = "SELECT * FROM movimiento WHERE producto_id=? ORDER BY fecha DESC";
        List<Movimiento> lista = new ArrayList<>();
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DataAccessException("Error al listar movimientos", e);
        }
    }

    @Override
    public List<Movimiento> listarUltimos(int limite) {
        String sql = "SELECT * FROM movimiento ORDER BY fecha DESC LIMIT ?";
        List<Movimiento> lista = new ArrayList<>();
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DataAccessException("Error al listar movimientos", e);
        }
    }

    private Movimiento mapear(ResultSet rs) throws SQLException {
        Integer origen = rs.getObject("ubicacion_origen_id") == null ? null : rs.getInt("ubicacion_origen_id");
        Integer destino = rs.getObject("ubicacion_destino_id") == null ? null : rs.getInt("ubicacion_destino_id");
        return new Movimiento(
                rs.getInt("id"),
                rs.getInt("producto_id"),
                origen,
                destino,
                TipoMovimiento.valueOf(rs.getString("tipo")),
                rs.getInt("cantidad"),
                rs.getInt("usuario_id"),
                rs.getTimestamp("fecha").toLocalDateTime());
    }
}
