package co.sena.adso.inventario.web;

import co.sena.adso.inventario.security.Csrf;
import co.sena.adso.inventario.service.NotFoundException;
import co.sena.adso.inventario.service.ProductoService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Elimina un producto mediante POST. La acción se confirma en el navegador y
 * se protege con token CSRF.
 */
@WebServlet(name = "ProductoDeleteServlet", urlPatterns = "/productos/eliminar")
public class ProductoDeleteServlet extends HttpServlet {

    private final ProductoService productoService = new ProductoService();

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        if (!Csrf.esValido(solicitud)) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "La solicitud no pudo validarse. Recargue la página e intente nuevamente.");
            return;
        }

        try {
            long id = WebUtils.idRequerido(WebUtils.texto(solicitud, "id"));
            productoService.eliminar(id);
            Flash.exito(solicitud.getSession(), "Producto eliminado correctamente.");
            WebUtils.redirigir(solicitud, respuesta, "/productos");
        } catch (NumberFormatException ex) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identificador de producto inválido.");
        } catch (NotFoundException ex) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, ex.getMessage());
        }
    }
}
