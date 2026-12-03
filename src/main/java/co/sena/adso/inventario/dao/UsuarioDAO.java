package co.sena.adso.inventario.dao;

import co.sena.adso.inventario.model.Usuario;

import java.util.Optional;

/**
 * Acceso a los usuarios del sistema.
 */
public interface UsuarioDAO {

    Optional<CredencialUsuario> buscarCredencial(String correo);

    record CredencialUsuario(Usuario usuario, String hash, String salt, boolean activo) {
    }
}
