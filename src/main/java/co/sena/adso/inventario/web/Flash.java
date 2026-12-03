package co.sena.adso.inventario.web;

import jakarta.servlet.http.HttpSession;

/**
 * Mensajes temporales que se muestran una sola vez después de una redirección
 * (patrón Post/Redirect/Get).
 */
public final class Flash {

    public static final String EXITO = "flashExito";
    public static final String ERROR = "flashError";

    private Flash() {
    }

    public static void exito(HttpSession sesion, String mensaje) {
        sesion.setAttribute(EXITO, mensaje);
    }

    public static void error(HttpSession sesion, String mensaje) {
        sesion.setAttribute(ERROR, mensaje);
    }
}
