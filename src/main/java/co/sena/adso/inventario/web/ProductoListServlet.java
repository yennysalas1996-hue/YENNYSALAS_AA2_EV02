package co.sena.adso.inventario.web;

import co.sena.adso.inventario.model.Categorias;
import co.sena.adso.inventario.model.FiltroProductos;
import co.sena.adso.inventario.model.PaginaProductos;
import co.sena.adso.inventario.service.ProductoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Listado de productos con búsqueda, filtros y paginación mediante GET.
 */
@WebServlet(name = "ProductoListServlet", urlPatterns = "/productos")
public class ProductoListServlet extends HttpServlet {

    private final ProductoService productoService = new ProductoService();

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String q = WebUtils.texto(solicitud, "q");
        String categoria = WebUtils.texto(solicitud, "categoria");
        if (!categoria.isEmpty() && !Categorias.esValida(categoria)) {
            categoria = "";
        }
        String estado = WebUtils.texto(solicitud, "estado");
        int paginaSolicitada = entero(WebUtils.texto(solicitud, "pagina"), 1);

        FiltroProductos filtro = new FiltroProductos(q, categoria, estado,
                paginaSolicitada, FiltroProductos.TAMANO_PAGINA);
        PaginaProductos pagina = productoService.listar(filtro);
        FiltroProductos filtroAjustado = new FiltroProductos(q, categoria, estado,
                pagina.getPagina(), pagina.getTamano());

        solicitud.setAttribute("pagina", pagina);
        solicitud.setAttribute("filtro", filtroAjustado);
        solicitud.setAttribute("categorias", productoService.categorias());
        solicitud.setAttribute("resumen", productoService.resumen());
        solicitud.setAttribute("activeNav", "productos");
        WebUtils.vista(solicitud, respuesta, "productos/lista.jsp");
    }

    private int entero(String valor, int porDefecto) {
        try {
            return Math.max(1, Integer.parseInt(valor));
        } catch (NumberFormatException ex) {
            return porDefecto;
        }
    }
}
