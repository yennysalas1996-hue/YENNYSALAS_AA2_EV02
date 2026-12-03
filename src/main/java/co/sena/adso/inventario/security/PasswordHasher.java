package co.sena.adso.inventario.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Hash de contraseñas con PBKDF2-HMAC-SHA256 y sal aleatoria.
 * Nunca se almacena la contraseña en texto plano.
 */
public final class PasswordHasher {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 210_000;
    private static final int LONGITUD_CLAVE = 256;
    private static final int LONGITUD_SAL = 16;

    private PasswordHasher() {
    }

    public static ResultadoHash generar(String clave) {
        if (clave == null || clave.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
        byte[] sal = new byte[LONGITUD_SAL];
        new SecureRandom().nextBytes(sal);
        byte[] hash = calcular(clave, sal);
        return new ResultadoHash(
                Base64.getEncoder().encodeToString(hash),
                Base64.getEncoder().encodeToString(sal)
        );
    }

    public static boolean verificar(String clave, String hashEsperado, String salBase64) {
        if (clave == null || clave.isEmpty() || hashEsperado == null || salBase64 == null) {
            return false;
        }
        try {
            byte[] sal = Base64.getDecoder().decode(salBase64);
            byte[] esperado = Base64.getDecoder().decode(hashEsperado);
            byte[] calculado = calcular(clave, sal);
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] calcular(String clave, byte[] sal) {
        PBEKeySpec especificacion = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, LONGITUD_CLAVE);
        try {
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(ALGORITMO);
            return fabrica.generateSecret(especificacion).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("No fue posible calcular el hash de la contraseña.", ex);
        } finally {
            especificacion.clearPassword();
        }
    }

    public record ResultadoHash(String hash, String salt) {
    }
}
