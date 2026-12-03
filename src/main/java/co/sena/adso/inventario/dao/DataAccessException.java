package co.sena.adso.inventario.dao;

/**
 * Error controlado de acceso a datos. Evita exponer SQLException a la capa web.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
