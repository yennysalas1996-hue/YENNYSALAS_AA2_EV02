package co.sena.adso.inventario.web;

import co.sena.adso.inventario.security.Csrf;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Cierra la sesión mediante POST para evitar cierres accidentales por enlaces.
 */
@WebServlet(name = "LogoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        if (!Csrf.esValido(solicitud)) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "La solicitud no pudo validarse. Recargue la página e intente nuevamente.");
            return;
        }
        HttpSession sesion = solicitud.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        WebUtils.redirigir(solicitud, respuesta, "/login?salir=1");
    }

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        respuesta.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "El cierre de sesión se realiza por POST.");
    }
}
