package co.sena.adso.inventario.web;

import co.sena.adso.inventario.service.ProductoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Panel principal con indicadores del inventario.
 */
@WebServlet(name = "InicioServlet", urlPatterns = "/inicio")
public class InicioServlet extends HttpServlet {

    private final ProductoService productoService = new ProductoService();

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        solicitud.setAttribute("resumen", productoService.resumen());
        solicitud.setAttribute("stockBajo", productoService.stockBajo(5));
        solicitud.setAttribute("recientes", productoService.recientes(5));
        solicitud.setAttribute("activeNav", "inicio");
        WebUtils.vista(solicitud, respuesta, "inicio.jsp");
    }
}
