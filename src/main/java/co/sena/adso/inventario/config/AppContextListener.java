package co.sena.adso.inventario.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Arranca la base de datos cuando se despliega la aplicacion en Tomcat.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        try {
            DatabaseInitializer.inicializar();
            evento.getServletContext().log("Aplicacion de inventario iniciada correctamente.");
        } catch (Exception ex) {
            evento.getServletContext().log("No fue posible inicializar la base de datos.", ex);
            throw new IllegalStateException("Error al inicializar la aplicacion", ex);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        evento.getServletContext().log("Aplicacion de inventario detenida.");
    }
}
