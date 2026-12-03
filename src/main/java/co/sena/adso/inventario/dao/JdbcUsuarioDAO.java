package co.sena.adso.inventario.dao;

import co.sena.adso.inventario.config.Database;
import co.sena.adso.inventario.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Implementacion JDBC para la autenticacion de usuarios.
 */
public class JdbcUsuarioDAO implements UsuarioDAO {

    @Override
    public Optional<CredencialUsuario> buscarCredencial(String correo) {
        String sql = "SELECT id, nombre, correo, clave_hash, salt, rol, activo "
                + "FROM usuarios WHERE LOWER(correo) = LOWER(?)";
        try (Connection conexion = Database.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, correo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }
                Usuario usuario = new Usuario(
                        resultado.getLong("id"),
                        resultado.getString("nombre"),
                        resultado.getString("correo"),
                        resultado.getString("rol")
                );
                return Optional.of(new CredencialUsuario(
                        usuario,
                        resultado.getString("clave_hash"),
                        resultado.getString("salt"),
                        resultado.getBoolean("activo")
                ));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible consultar el usuario.", ex);
        }
    }

    /**
     * Crea un usuario. Lo usa el inicializador de datos y las pruebas.
     */
    public long crear(String nombre, String correo, String hash, String salt, String rol) {
        try (Connection conexion = Database.getConnection()) {
            return crear(conexion, nombre, correo, hash, salt, rol);
        } catch (SQLException ex) {
            throw new DataAccessException("No fue posible crear el usuario.", ex);
        }
    }

    public long crear(Connection conexion, String nombre, String correo, String hash, String salt, String rol)
            throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, correo, clave_hash, salt, rol, activo) "
                + "VALUES (?, ?, ?, ?, ?, TRUE)";
        try (PreparedStatement sentencia = conexion.prepareStatement(
                sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, nombre);
            sentencia.setString(2, correo.toLowerCase());
            sentencia.setString(3, hash);
            sentencia.setString(4, salt);
            sentencia.setString(5, rol);
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                return llaves.next() ? llaves.getLong(1) : 0L;
            }
        }
    }
}
