package co.sena.adso.inventario.web.filter;

import co.sena.adso.inventario.security.Csrf;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Locale;

/**
 * Cabeceras de seguridad, política CSP, control de caché y generación del
 * token CSRF para las páginas dinámicas.
 */
@WebFilter(filterName = "SecurityHeadersFilter", urlPatterns = "/*")
public class SecurityHeadersFilter implements Filter {

    @Override
    public void doFilter(ServletRequest solicitud, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        HttpServletRequest peticion = (HttpServletRequest) solicitud;
        HttpServletResponse respuestaHttp = (HttpServletResponse) respuesta;

        respuestaHttp.setHeader("X-Content-Type-Options", "nosniff");
        respuestaHttp.setHeader("X-Frame-Options", "DENY");
        respuestaHttp.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        respuestaHttp.setHeader("Permissions-Policy", "geolocation=(), microphone=(), camera=()");
        respuestaHttp.setHeader("Content-Security-Policy",
                "default-src 'self'; img-src 'self' data:; style-src 'self'; script-src 'self'; "
                        + "font-src 'self'; connect-src 'self'; form-action 'self'; "
                        + "frame-ancestors 'none'; base-uri 'self'; object-src 'none'");

        if (!esRecursoEstatico(peticion)) {
            respuestaHttp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
            respuestaHttp.setHeader("Pragma", "no-cache");
            Csrf.obtenerOCrear(peticion.getSession(true));
        }

        cadena.doFilter(solicitud, respuesta);
    }

    private boolean esRecursoEstatico(HttpServletRequest peticion) {
        String ruta = peticion.getRequestURI().toLowerCase(Locale.ROOT);
        return ruta.startsWith(peticion.getContextPath() + "/css/")
                || ruta.startsWith(peticion.getContextPath() + "/js/")
                || ruta.startsWith(peticion.getContextPath() + "/img/")
                || ruta.endsWith(".css")
                || ruta.endsWith(".js")
                || ruta.endsWith(".png")
                || ruta.endsWith(".jpg")
                || ruta.endsWith(".jpeg")
                || ruta.endsWith(".svg")
                || ruta.endsWith(".ico")
                || ruta.endsWith(".woff2");
    }
}
