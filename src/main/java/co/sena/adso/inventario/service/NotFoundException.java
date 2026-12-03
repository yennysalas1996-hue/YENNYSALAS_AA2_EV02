package co.sena.adso.inventario.service;

/**
 * Se lanza cuando el recurso solicitado no existe.
 */
public class NotFoundException extends Exception {

    public NotFoundException(String mensaje) {
        super(mensaje);
    }
}
