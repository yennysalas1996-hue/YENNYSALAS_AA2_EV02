package co.sena.adso.inventario.web.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

/**
 * Fuerza UTF-8 en todas las solicitudes y respuestas para que las tildes y
 * caracteres especiales se conserven correctamente.
 */
@WebFilter(filterName = "EncodingFilter", urlPatterns = "/*")
public class EncodingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest solicitud, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        if (solicitud.getCharacterEncoding() == null) {
            solicitud.setCharacterEncoding("UTF-8");
        }
        respuesta.setCharacterEncoding("UTF-8");
        cadena.doFilter(solicitud, respuesta);
    }
}
