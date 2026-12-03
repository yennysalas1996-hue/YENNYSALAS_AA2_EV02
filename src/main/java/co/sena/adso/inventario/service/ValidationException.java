package co.sena.adso.inventario.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Errores de validacion de negocio asociados a cada campo del formulario.
 */
public class ValidationException extends Exception {

    private final Map<String, String> errores;

    public ValidationException(Map<String, String> errores) {
        super("La información del formulario no es válida.");
        this.errores = Collections.unmodifiableMap(new LinkedHashMap<>(errores));
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
