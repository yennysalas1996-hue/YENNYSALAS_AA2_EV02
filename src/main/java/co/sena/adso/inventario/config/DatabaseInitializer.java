package co.sena.adso.inventario.config;

import co.sena.adso.inventario.dao.JdbcUsuarioDAO;
import co.sena.adso.inventario.security.PasswordHasher;
import org.h2.tools.RunScript;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Crea el esquema y carga los datos iniciales la primera vez que arranca la
 * aplicacion. Es idempotente: si ya existen datos no vuelve a insertarlos.
 */
public final class DatabaseInitializer {

    private static final Logger LOG = Logger.getLogger(DatabaseInitializer.class.getName());

    private DatabaseInitializer() {
    }

    public static void inicializar() throws SQLException, IOException {
        Database.prepararDirectorio();
        try (Connection conexion = Database.getConnection()) {
            ejecutarScript(conexion, "/db/schema.sql");
            cargarProductos(conexion);
            cargarAdministrador(conexion);
        }
        LOG.info(() -> "Base de datos inicializada: " + Database.url());
    }

    private static void ejecutarScript(Connection conexion, String recurso) throws SQLException, IOException {
        try (InputStream entrada = DatabaseInitializer.class.getResourceAsStream(recurso)) {
            if (entrada == null) {
                throw new IOException("No se encontro el recurso " + recurso);
            }
            try (Reader lector = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {
                RunScript.execute(conexion, lector);
            }
        }
    }

    private static void cargarProductos(Connection conexion) throws SQLException, IOException {
        if (contar(conexion, "productos") == 0) {
            ejecutarScript(conexion, "/db/seed-productos.sql");
            LOG.info(() -> "Productos de demostracion cargados.");
        }
    }

    private static void cargarAdministrador(Connection conexion) throws SQLException {
        if (contar(conexion, "usuarios") > 0) {
            return;
        }
        String nombre = valor("ADMIN_NOMBRE", "Administrador Ferreteria");
        String correo = valor("ADMIN_CORREO", "admin@ferreteria.co");
        String clave = valor("ADMIN_CLAVE", "Admin123*");

        PasswordHasher.ResultadoHash resultado = PasswordHasher.generar(clave);
        new JdbcUsuarioDAO().crear(conexion, nombre, correo, resultado.hash(), resultado.salt(),
                "ADMINISTRADOR");
        LOG.log(Level.INFO, "Usuario administrador inicial creado: {0}", correo);
    }

    private static String valor(String variable, String porDefecto) {
        String valor = System.getenv(variable);
        return valor == null || valor.isBlank() ? porDefecto : valor;
    }

    private static long contar(Connection conexion, String tabla) throws SQLException {
        try (Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            resultado.next();
            return resultado.getLong(1);
        }
    }
}
