package cl.logitrack.inventario.data.mysql;

import cl.logitrack.inventario.data.DataAccessException;
import cl.logitrack.inventario.data.ProductoDao;
import cl.logitrack.inventario.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC/MySQL de {@link ProductoDao} (RF-01).
 *
 * <p>Usa {@link PreparedStatement} en todas las consultas para prevenir
 * inyeccion SQL (estandar de seguridad). El mapeo entre filas y objetos se
 * concentra en {@link #mapear(ResultSet)}.</p>
 */
public class MySqlProductoDao implements ProductoDao {

    private final ConexionMySql conexion;

    public MySqlProductoDao(ConexionMySql conexion) {
        this.conexion = conexion;
    }

    @Override
    public Producto crear(Producto p) {
        String sql = "INSERT INTO producto (sku, nombre, descripcion, categoria_id, unidad_medida, "
                + "stock_minimo, activo) VALUES (?,?,?,?,?,?,?)";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getSku());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            if (p.getCategoriaId() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, p.getCategoriaId());
            }
            ps.setString(5, p.getUnidadMedida());
            ps.setInt(6, p.getStockMinimo());
            ps.setBoolean(7, p.isActivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
            return p;
        } catch (SQLException e) {
            throw new DataAccessException("Error al crear producto", e);
        }
    }

    @Override
    public void actualizar(Producto p) {
        String sql = "UPDATE producto SET sku=?, nombre=?, descripcion=?, categoria_id=?, "
                + "unidad_medida=?, stock_minimo=?, activo=? WHERE id=?";
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getSku());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            if (p.getCategoriaId() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, p.getCategoriaId());
            }
            ps.setString(5, p.getUnidadMedida());
            ps.setInt(6, p.getStockMinimo());
            ps.setBoolean(7, p.isActivo());
            ps.setInt(8, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar producto", e);
        }
    }

    @Override
    public void eliminarLogico(int id) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement("UPDATE producto SET activo=0 WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error al eliminar producto", e);
        }
    }

    @Override
    public Optional<Producto> buscarPorId(int id) {
        return buscarUno("SELECT * FROM producto WHERE id=?", ps -> ps.setInt(1, id));
    }

    @Override
    public Optional<Producto> buscarPorSku(String sku) {
        return buscarUno("SELECT * FROM producto WHERE sku=?", ps -> ps.setString(1, sku));
    }

    @Override
    public List<Producto> listarActivos() {
        return buscarVarios("SELECT * FROM producto WHERE activo=1 ORDER BY nombre", ps -> { });
    }

    @Override
    public List<Producto> buscarPorTexto(String texto) {
        String like = "%" + (texto == null ? "" : texto) + "%";
        return buscarVarios(
                "SELECT * FROM producto WHERE activo=1 AND (nombre LIKE ? OR sku LIKE ?) ORDER BY nombre",
                ps -> {
                    ps.setString(1, like);
                    ps.setString(2, like);
                });
    }

    // ------------------------------------------------------------------
    // Utilidades internas
    // ------------------------------------------------------------------

    private interface Parametrizador {
        void aplicar(PreparedStatement ps) throws SQLException;
    }

    private Optional<Producto> buscarUno(String sql, Parametrizador parametros) {
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            parametros.aplicar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al consultar producto", e);
        }
    }

    private List<Producto> buscarVarios(String sql, Parametrizador parametros) {
        List<Producto> lista = new ArrayList<>();
        try (Connection cn = conexion.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            parametros.aplicar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new DataAccessException("Error al listar productos", e);
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Integer categoriaId = rs.getObject("categoria_id") == null ? null : rs.getInt("categoria_id");
        return new Producto(
                rs.getInt("id"),
                rs.getString("sku"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                categoriaId,
                rs.getString("unidad_medida"),
                rs.getInt("stock_minimo"),
                rs.getBoolean("activo"));
    }
}
