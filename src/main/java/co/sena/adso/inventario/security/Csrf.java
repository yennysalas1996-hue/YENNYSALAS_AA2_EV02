package co.sena.adso.inventario.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Proteccion CSRF basada en token sincronico por sesion.
 * Todos los formularios con method="post" incluyen el token oculto y los
 * servlets lo validan antes de modificar informacion.
 */
public final class Csrf {

    public static final String PARAMETRO = "csrfToken";
    public static final String ATRIBUTO_SESION = "csrfToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    private Csrf() {
    }

    public static String obtenerOCrear(HttpSession sesion) {
        String token = (String) sesion.getAttribute(ATRIBUTO_SESION);
        if (token == null || token.isBlank()) {
            token = generar();
            sesion.setAttribute(ATRIBUTO_SESION, token);
        }
        return token;
    }

    public static void renovar(HttpSession sesion) {
        sesion.setAttribute(ATRIBUTO_SESION, generar());
    }

    public static boolean esValido(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        if (sesion == null) {
            return false;
        }
        Object esperado = sesion.getAttribute(ATRIBUTO_SESION);
        String recibido = solicitud.getParameter(PARAMETRO);
        if (!(esperado instanceof String tokenEsperado) || recibido == null || recibido.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                tokenEsperado.getBytes(StandardCharsets.UTF_8),
                recibido.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String generar() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
