package co.sena.adso.inventario.web;

import co.sena.adso.inventario.model.Categorias;
import co.sena.adso.inventario.model.Producto;
import co.sena.adso.inventario.service.NotFoundException;
import co.sena.adso.inventario.service.ProductoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Muestra el formulario HTML de creación o edición (método GET).
 */
@WebServlet(name = "ProductoFormServlet", urlPatterns = {"/productos/nuevo", "/productos/editar"})
public class ProductoFormServlet extends HttpServlet {

    private final ProductoService productoService = new ProductoService();

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        Producto producto;
        String modo;

        if ("/productos/editar".equals(solicitud.getServletPath())) {
            long id;
            try {
                id = WebUtils.idRequerido(WebUtils.texto(solicitud, "id"));
            } catch (NumberFormatException ex) {
                respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identificador de producto inválido.");
                return;
            }
            try {
                producto = productoService.obtener(id);
            } catch (NotFoundException ex) {
                respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, ex.getMessage());
                return;
            }
            modo = "editar";
        } else {
            producto = new Producto();
            producto.setCategoria(Categorias.TODAS.get(0));
            producto.setActivo(true);
            modo = "crear";
        }

        solicitud.setAttribute("producto", producto);
        solicitud.setAttribute("errores", Map.of());
        solicitud.setAttribute("modo", modo);
        solicitud.setAttribute("categorias", productoService.categorias());
        solicitud.setAttribute("activeNav", "productos");
        WebUtils.vista(solicitud, respuesta, "productos/formulario.jsp");
    }
}
