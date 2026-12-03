package co.sena.adso.inventario.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fabrica de conexiones JDBC. La URL se puede cambiar con la variable de
 * entorno DB_URL o con la propiedad de sistema inventario.db.url.
 */
public final class Database {

    private static final String PREFIJO_ARCHIVO = "jdbc:h2:file:";

    static {
        try {
            // Registro explícito: algunos contenedores aíslan los drivers del
            // classloader de la aplicación y DriverManager no los detecta solo.
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException ex) {
            throw new ExceptionInInitializerError("No se encontró el driver JDBC de H2.");
        }
    }

    private Database() {
    }

    public static String url() {
        String propiedad = System.getProperty("inventario.db.url");
        if (propiedad != null && !propiedad.isBlank()) {
            return propiedad.trim();
        }
        String variable = System.getenv("DB_URL");
        if (variable != null && !variable.isBlank()) {
            return variable.trim();
        }
        Path archivo = Path.of(System.getProperty("user.home"), "inventario-ferreteria", "inventario");
        return PREFIJO_ARCHIVO + archivo.toString().replace('\\', '/') + ";DB_CLOSE_ON_EXIT=FALSE";
    }

    public static String usuario() {
        return valorConfigurado("inventario.db.user", "DB_USER", "sa");
    }

    public static String clave() {
        return valorConfigurado("inventario.db.password", "DB_PASSWORD", "");
    }

    private static String valorConfigurado(String propiedad, String variable, String porDefecto) {
        String valor = System.getProperty(propiedad);
        if (valor != null) {
            return valor;
        }
        valor = System.getenv(variable);
        return valor == null ? porDefecto : valor;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(), usuario(), clave());
    }

    /**
     * H2 no crea las carpetas intermedias del archivo de base de datos.
     */
    public static void prepararDirectorio() throws IOException {
        String url = url();
        if (!url.startsWith(PREFIJO_ARCHIVO)) {
            return;
        }
        String ruta = url.substring(PREFIJO_ARCHIVO.length());
        int fin = ruta.indexOf(';');
        if (fin >= 0) {
            ruta = ruta.substring(0, fin);
        }
        Path archivo = Path.of(ruta);
        Path carpeta = archivo.getParent();
        if (carpeta != null && !Files.exists(carpeta)) {
            Files.createDirectories(carpeta);
        }
    }

    public static boolean esBaseEnMemoria() {
        return url().startsWith("jdbc:h2:mem:");
    }
}
