package co.sena.adso.inventario.web.filter;

import co.sena.adso.inventario.model.Usuario;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Protege las rutas privadas. Si no hay un usuario en sesión, redirige al
 * formulario de ingreso.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {
        "/inicio", "/productos", "/productos/*", "/logout"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest solicitud, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        HttpServletRequest peticion = (HttpServletRequest) solicitud;
        HttpServletResponse respuestaHttp = (HttpServletResponse) respuesta;
        HttpSession sesion = peticion.getSession(false);
        Object valor = sesion == null ? null : sesion.getAttribute("usuario");

        if (valor instanceof Usuario) {
            cadena.doFilter(solicitud, respuesta);
            return;
        }
        respuestaHttp.sendRedirect(peticion.getContextPath() + "/login?requerido=1");
    }
}
