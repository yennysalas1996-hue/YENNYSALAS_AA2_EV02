package co.sena.adso.inventario.dao;

import co.sena.adso.inventario.config.Database;
import co.sena.adso.inventario.model.FiltroProductos;
import co.sena.adso.inventario.model.Producto;
import co.sena.adso.inventario.model.ResumenInventario;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC sobre H2. Todas las consultas usan PreparedStatement
 * para prevenir inyeccion SQL.
 */
public class JdbcProductoDAO implements ProductoDAO {

    private static final String COLUMNAS =
            "id, codigo, nombre, descripcion, categoria, precio, stock, stock_minimo, activo, fecha_registro";

    @Override
    public List<Producto> buscar(FiltroProductos filtro) {
        List<Object> parametros = new ArrayList<>();
        String donde = construirWhere(filtro, parametros);
        String sql = "SELECT " + COLUMNAS + " FROM productos" + donde
                + " ORDER BY activo DESC, nombre ASC LIMIT ? OFFSET ?";
        parametros.add(filtro.getTamano());
        parametros.add(filtro.getOffset());

        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            asignarParametros(sentencia, parametros);
            try (ResultSet resultado = sentencia.executeQuery()) {
                List<Producto> productos = new ArrayList<>();
                while (resultado.next()) {
                    productos.add(mapear(resultado));
                }
                return productos;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible consultar los productos.", ex);
        }
    }

    @Override
    public long contar(FiltroProductos filtro) {
        List<Object> parametros = new ArrayList<>();
        String donde = construirWhere(filtro, parametros);
        String sql = "SELECT COUNT(*) FROM productos" + donde;

        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            asignarParametros(sentencia, parametros);
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getLong(1);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible contar los productos.", ex);
        }
    }

    @Override
    public Optional<Producto> buscarPorId(long id) {
        String sql = "SELECT " + COLUMNAS + " FROM productos WHERE id = ?";
        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setLong(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible consultar el producto.", ex);
        }
    }

    @Override
    public boolean existeCodigo(String codigo, Long excluirId) {
        String sql = "SELECT COUNT(*) FROM productos WHERE UPPER(codigo) = UPPER(?)"
                + (excluirId == null ? "" : " AND id <> ?");
        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);
            if (excluirId != null) {
                sentencia.setLong(2, excluirId);
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible validar el código del producto.", ex);
        }
    }

    @Override
    public Producto crear(Producto producto) {
        String sql = "INSERT INTO productos "
                + "(codigo, nombre, descripcion, categoria, precio, stock, stock_minimo, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, producto.getCodigo());
            sentencia.setString(2, producto.getNombre());
            sentencia.setString(3, producto.getDescripcion());
            sentencia.setString(4, producto.getCategoria());
            sentencia.setBigDecimal(5, producto.getPrecio());
            sentencia.setInt(6, producto.getStock());
            sentencia.setInt(7, producto.getStockMinimo());
            sentencia.setBoolean(8, producto.isActivo());
            sentencia.executeUpdate();

            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    long id = llaves.getLong(1);
                    return buscarPorId(id).orElseThrow(
                            () -> new DataAccessException("No se encontró el producto recién creado.", null));
                }
            }
            throw new DataAccessException("La base de datos no devolvió el identificador del producto.", null);
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible crear el producto.", ex);
        }
    }

    @Override
    public void actualizar(Producto producto) {
        String sql = "UPDATE productos SET codigo = ?, nombre = ?, descripcion = ?, categoria = ?, "
                + "precio = ?, stock = ?, stock_minimo = ?, activo = ? WHERE id = ?";

        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, producto.getCodigo());
            sentencia.setString(2, producto.getNombre());
            sentencia.setString(3, producto.getDescripcion());
            sentencia.setString(4, producto.getCategoria());
            sentencia.setBigDecimal(5, producto.getPrecio());
            sentencia.setInt(6, producto.getStock());
            sentencia.setInt(7, producto.getStockMinimo());
            sentencia.setBoolean(8, producto.isActivo());
            sentencia.setLong(9, producto.getId());
            sentencia.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible actualizar el producto.", ex);
        }
    }

    @Override
    public void eliminar(long id) {
        String sql = "DELETE FROM productos WHERE id = ?";
        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setLong(1, id);
            sentencia.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible eliminar el producto.", ex);
        }
    }

    @Override
    public ResumenInventario resumen() {
        String sql = "SELECT COUNT(*) AS total, "
                + "COALESCE(SUM(CASE WHEN activo = TRUE THEN 1 ELSE 0 END), 0) AS activos, "
                + "COALESCE(SUM(CASE WHEN activo = FALSE THEN 1 ELSE 0 END), 0) AS inactivos, "
                + "COALESCE(SUM(CASE WHEN activo = TRUE AND stock <= stock_minimo THEN 1 ELSE 0 END), 0) AS stock_bajo, "
                + "COALESCE(SUM(precio * stock), 0) AS valor "
                + "FROM productos";

        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            resultado.next();
            BigDecimal valor = resultado.getBigDecimal("valor");
            return new ResumenInventario(
                    resultado.getLong("total"),
                    resultado.getLong("activos"),
                    resultado.getLong("inactivos"),
                    resultado.getLong("stock_bajo"),
                    valor
            );
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible calcular el resumen del inventario.", ex);
        }
    }

    @Override
    public List<Producto> listarStockBajo(int limite) {
        String sql = "SELECT " + COLUMNAS + " FROM productos "
                + "WHERE activo = TRUE AND stock <= stock_minimo "
                + "ORDER BY (stock_minimo - stock) DESC, stock ASC, nombre ASC LIMIT ?";
        return listarConLimite(sql, limite);
    }

    @Override
    public List<Producto> listarRecientes(int limite) {
        String sql = "SELECT " + COLUMNAS + " FROM productos "
                + "ORDER BY fecha_registro DESC, id DESC LIMIT ?";
        return listarConLimite(sql, limite);
    }

    private List<Producto> listarConLimite(String sql, int limite) {
        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, Math.max(1, Math.min(limite, 50)));
            try (ResultSet resultado = sentencia.executeQuery()) {
                List<Producto> productos = new ArrayList<>();
                while (resultado.next()) {
                    productos.add(mapear(resultado));
                }
                return productos;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible consultar los productos destacados.", ex);
        }
    }

    private String construirWhere(FiltroProductos filtro, List<Object> parametros) {
        StringBuilder donde = new StringBuilder(" WHERE 1 = 1");

        if (!filtro.getQ().isEmpty()) {
            donde.append(" AND (UPPER(codigo) LIKE ? OR UPPER(nombre) LIKE ? OR UPPER(descripcion) LIKE ?)");
            String patron = "%" + filtro.getQ().toUpperCase(java.util.Locale.ROOT) + "%";
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }
        if (!filtro.getCategoria().isEmpty()) {
            donde.append(" AND categoria = ?");
            parametros.add(filtro.getCategoria());
        }
        if ("activos".equals(filtro.getEstado())) {
            donde.append(" AND activo = TRUE");
        } else if ("inactivos".equals(filtro.getEstado())) {
            donde.append(" AND activo = FALSE");
        }
        return donde.toString();
    }

    private void asignarParametros(PreparedStatement sentencia, List<Object> parametros) throws SQLException {
        for (int i = 0; i < parametros.size(); i++) {
            sentencia.setObject(i + 1, parametros.get(i));
        }
    }

    private Producto mapear(ResultSet resultado) throws SQLException {
        Timestamp fecha = resultado.getTimestamp("fecha_registro");
        Producto producto = new Producto();
        producto.setId(resultado.getLong("id"));
        producto.setCodigo(resultado.getString("codigo"));
        producto.setNombre(resultado.getString("nombre"));
        producto.setDescripcion(resultado.getString("descripcion"));
        producto.setCategoria(resultado.getString("categoria"));
        producto.setPrecio(resultado.getBigDecimal("precio"));
        producto.setStock(resultado.getInt("stock"));
        producto.setStockMinimo(resultado.getInt("stock_minimo"));
        producto.setActivo(resultado.getBoolean("activo"));
        producto.setFechaRegistro(fecha == null ? null : fecha.toLocalDateTime());
        return producto;
    }
}
