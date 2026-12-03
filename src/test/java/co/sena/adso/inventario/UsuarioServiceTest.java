package co.sena.adso.inventario;

import co.sena.adso.inventario.dao.UsuarioDAO;
import co.sena.adso.inventario.model.Usuario;
import co.sena.adso.inventario.security.PasswordHasher;
import co.sena.adso.inventario.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioServiceTest {

    private static final String CLAVE = "Clave123*";
    private static final String CORREO = "admin@ferreteria.co";

    private PasswordHasher.ResultadoHash hash;
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        hash = PasswordHasher.generar(CLAVE);
        Usuario usuario = new Usuario(1L, "Administrador", CORREO, "ADMINISTRADOR");
        UsuarioDAO dao = correo -> Optional.of(
                new UsuarioDAO.CredencialUsuario(usuario, hash.hash(), hash.salt(), true));
        service = new UsuarioService(dao);
    }

    @Test
    void autenticaConCorreoYClaveCorrectos() {
        Optional<Usuario> resultado = service.autenticar("  ADMIN@FERRETERIA.CO  ", CLAVE);

        assertTrue(resultado.isPresent());
        assertEquals(CORREO, resultado.get().getCorreo());
        assertEquals("ADMINISTRADOR", resultado.get().getRol());
    }

    @Test
    void rechazaClaveIncorrecta() {
        assertTrue(service.autenticar(CORREO, "incorrecta").isEmpty());
    }

    @Test
    void rechazaUsuarioInactivo() {
        Usuario usuario = new Usuario(1L, "Administrador", CORREO, "ADMINISTRADOR");
        UsuarioDAO dao = correo -> Optional.of(
                new UsuarioDAO.CredencialUsuario(usuario, hash.hash(), hash.salt(), false));
        UsuarioService inactivo = new UsuarioService(dao);

        assertTrue(inactivo.autenticar(CORREO, CLAVE).isEmpty());
    }

    @Test
    void rechazaDatosVacios() {
        assertTrue(service.autenticar(null, CLAVE).isEmpty());
        assertTrue(service.autenticar("", CLAVE).isEmpty());
        assertTrue(service.autenticar(CORREO, null).isEmpty());
        assertTrue(service.autenticar(CORREO, "").isEmpty());
    }
}
