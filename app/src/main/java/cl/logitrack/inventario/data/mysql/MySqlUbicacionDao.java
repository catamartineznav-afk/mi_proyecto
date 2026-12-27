package cl.logitrack.inventario.data.mysql;

import cl.logitrack.inventario.data.DataAccessException;
import cl.logitrack.inventario.data.UbicacionDao;
import cl.logitrack.inventario.model.Ubicacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC/MySQL de {@link UbicacionDao} (RF-01).
 */
public class MySqlUbicacionDao implements UbicacionDao {

    private final ConexionMySql conexion;

    public MySqlUbicacionDao(ConexionMySql conexion) {
        this.conexion = conexion;
    }

    @Override
    public Ubicacion crear(Ubicacion u) {
        String sql = "INSERT INTO ubicacion (codigo, descripcion, zona, capacidad, activo) VALUES (?,?,?,?,?)";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getCodigo());
            ps.setString(2, u.getDescripcion());
            ps.setString(3, u.getZona());
            ps.setInt(4, u.getCapacidad());
            ps.setBoolean(5, u.isActivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setId(keys.getInt(1));
                }
            }
            return u;
        } catch (SQLException e) {
            throw new DataAccessException("Error al crear ubicacion", e);
        }
    }

    @Override
    public void actualizar(Ubicacion u) {
        String sql = "UPDATE ubicacion SET codigo=?, descripcion=?, zona=?, capacidad=?, activo=? WHERE id=?";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getCodigo());
            ps.setString(2, u.getDescripcion());
            ps.setString(3, u.getZona());
            ps.setInt(4, u.getCapacidad());
            ps.setBoolean(5, u.isActivo());
            ps.setInt(6, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar ubicacion", e);
        }
    }

    @Override
    public void eliminarLogico(int id) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("UPDATE ubicacion SET activo=0 WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al eliminar ubicacion", e);
        }
    }

    @Override
    public Optional<Ubicacion> buscarPorId(int id) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM ubicacion WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al consultar ubicacion", e);
        }
    }

    @Override
    public Optional<Ubicacion> buscarPorCodigo(String codigo) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM ubicacion WHERE codigo=?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al consultar ubicacion", e);
        }
    }

    @Override
    public List<Ubicacion> listarActivas() {
        List<Ubicacion> lista = new ArrayList<>();
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM ubicacion WHERE activo=1 ORDER BY codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new DataAccessException("Error al listar ubicaciones", e);
        }
    }

    private Ubicacion mapear(ResultSet rs) throws SQLException {
        return new Ubicacion(
                rs.getInt("id"),
                rs.getString("codigo"),
                rs.getString("descripcion"),
                rs.getString("zona"),
                rs.getInt("capacidad"),
                rs.getBoolean("activo"));
    }
}
