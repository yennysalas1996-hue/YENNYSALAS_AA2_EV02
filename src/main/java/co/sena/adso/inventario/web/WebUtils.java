package co.sena.adso.inventario.web;

import co.sena.adso.inventario.model.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Utilidades compartidas por los servlets.
 */
public final class WebUtils {

    private WebUtils() {
    }

    public static String texto(HttpServletRequest solicitud, String nombre) {
        String valor = solicitud.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    public static boolean marcado(HttpServletRequest solicitud, String nombre) {
        return solicitud.getParameter(nombre) != null;
    }

    public static long idRequerido(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new NumberFormatException("Identificador vacío.");
        }
        long id = Long.parseLong(valor.trim());
        if (id <= 0) {
            throw new NumberFormatException("Identificador inválido.");
        }
        return id;
    }

    public static Usuario usuario(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        if (sesion == null) {
            return null;
        }
        Object valor = sesion.getAttribute("usuario");
        return valor instanceof Usuario usuario ? usuario : null;
    }

    public static void redirigir(HttpServletRequest solicitud, HttpServletResponse respuesta, String ruta)
            throws IOException {
        respuesta.sendRedirect(solicitud.getContextPath() + ruta);
    }

    public static void vista(HttpServletRequest solicitud, HttpServletResponse respuesta, String vista)
            throws ServletException, IOException {
        solicitud.getRequestDispatcher("/WEB-INF/views/" + vista).forward(solicitud, respuesta);
    }

    public static String contexto(HttpServletRequest solicitud) {
        return solicitud.getContextPath();
    }
}
