package co.sena.adso.inventario.service;

import co.sena.adso.inventario.dao.JdbcUsuarioDAO;
import co.sena.adso.inventario.dao.UsuarioDAO;
import co.sena.adso.inventario.model.Usuario;
import co.sena.adso.inventario.security.PasswordHasher;

import java.util.Optional;

/**
 * Autenticación de usuarios con contraseñas protegidas mediante PBKDF2.
 */
public class UsuarioService {

    private final UsuarioDAO dao;

    public UsuarioService() {
        this(new JdbcUsuarioDAO());
    }

    public UsuarioService(UsuarioDAO dao) {
        this.dao = dao;
    }

    public Optional<Usuario> autenticar(String correo, String clave) {
        if (correo == null || correo.isBlank() || clave == null || clave.isEmpty()) {
            return Optional.empty();
        }
        Optional<UsuarioDAO.CredencialUsuario> credencial =
                dao.buscarCredencial(correo.trim().toLowerCase());
        if (credencial.isEmpty()) {
            return Optional.empty();
        }
        UsuarioDAO.CredencialUsuario datos = credencial.get();
        if (!datos.activo()) {
            return Optional.empty();
        }
        boolean coincide = PasswordHasher.verificar(clave, datos.hash(), datos.salt());
        return coincide ? Optional.of(datos.usuario()) : Optional.empty();
    }
}
