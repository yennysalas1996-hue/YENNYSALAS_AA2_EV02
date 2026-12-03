package co.sena.adso.inventario.model;

import java.util.List;

/**
 * Categorias permitidas para clasificar los productos.
 */
public final class Categorias {

    public static final List<String> TODAS = List.of(
            "Herramientas",
            "Ferretería",
            "Pinturas",
            "Eléctrico",
            "Plomería",
            "Jardín",
            "Seguridad industrial"
    );

    private Categorias() {
    }

    public static boolean esValida(String categoria) {
        return categoria != null && TODAS.contains(categoria);
    }
}
