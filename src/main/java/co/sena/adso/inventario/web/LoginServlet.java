package co.sena.adso.inventario.web;

import co.sena.adso.inventario.model.Usuario;
import co.sena.adso.inventario.security.Csrf;
import co.sena.adso.inventario.service.UsuarioService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

/**
 * Formulario de ingreso (GET) y autenticación (POST).
 */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private final UsuarioService usuarioService = new UsuarioService();

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (WebUtils.usuario(solicitud) != null) {
            WebUtils.redirigir(solicitud, respuesta, "/inicio");
            return;
        }
        solicitud.setAttribute("email", "");
        solicitud.setAttribute("activeNav", "login");
        WebUtils.vista(solicitud, respuesta, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (!Csrf.esValido(solicitud)) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "La solicitud no pudo validarse. Recargue la página e intente nuevamente.");
            return;
        }

        String correo = WebUtils.texto(solicitud, "correo");
        String clave = solicitud.getParameter("clave");
        Optional<Usuario> autenticado = usuarioService.autenticar(correo, clave);

        if (autenticado.isEmpty()) {
            solicitud.setAttribute("error", "Correo o contraseña incorrectos. Verifique sus datos e intente de nuevo.");
            solicitud.setAttribute("email", correo);
            respuesta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            WebUtils.vista(solicitud, respuesta, "login.jsp");
            return;
        }

        HttpSession anterior = solicitud.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        HttpSession sesion = solicitud.getSession(true);
        sesion.setAttribute("usuario", autenticado.get());
        Csrf.renovar(sesion);
        sesion.setMaxInactiveInterval(30 * 60);
        Flash.exito(sesion, "Bienvenido(a), " + autenticado.get().getNombre() + ".");
        WebUtils.redirigir(solicitud, respuesta, "/inicio");
    }
}
