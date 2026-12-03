package co.sena.adso.inventario.web;

import co.sena.adso.inventario.service.NotFoundException;
import co.sena.adso.inventario.service.ProductoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Detalle de un producto (GET).
 */
@WebServlet(name = "ProductoDetailServlet", urlPatterns = "/productos/detalle")
public class ProductoDetailServlet extends HttpServlet {

    private final ProductoService productoService = new ProductoService();

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        try {
            long id = WebUtils.idRequerido(WebUtils.texto(solicitud, "id"));
            solicitud.setAttribute("producto", productoService.obtener(id));
            solicitud.setAttribute("activeNav", "productos");
            WebUtils.vista(solicitud, respuesta, "productos/detalle.jsp");
        } catch (NumberFormatException ex) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identificador de producto inválido.");
        } catch (NotFoundException ex) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, ex.getMessage());
        }
    }
}
