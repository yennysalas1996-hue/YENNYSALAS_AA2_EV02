package co.sena.adso.inventario.web;

import co.sena.adso.inventario.model.Producto;
import co.sena.adso.inventario.security.Csrf;
import co.sena.adso.inventario.service.NotFoundException;
import co.sena.adso.inventario.service.ProductoService;
import co.sena.adso.inventario.service.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Procesa el formulario con method="post". Implementa validación del lado del
 * servidor, protección CSRF y patrón Post/Redirect/Get.
 */
@WebServlet(name = "ProductoSaveServlet", urlPatterns = "/productos/guardar")
public class ProductoSaveServlet extends HttpServlet {

    private final ProductoService productoService = new ProductoService();

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (!Csrf.esValido(solicitud)) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "La solicitud no pudo validarse. Recargue la página e intente nuevamente.");
            return;
        }

        Map<String, String> errores = new LinkedHashMap<>();
        Producto producto = new Producto();

        String idTexto = WebUtils.texto(solicitud, "id");
        if (!idTexto.isEmpty()) {
            try {
                producto.setId(WebUtils.idRequerido(idTexto));
            } catch (NumberFormatException ex) {
                respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identificador de producto inválido.");
                return;
            }
        }

        producto.setCodigo(WebUtils.texto(solicitud, "codigo"));
        producto.setNombre(WebUtils.texto(solicitud, "nombre"));
        producto.setDescripcion(WebUtils.texto(solicitud, "descripcion"));
        producto.setCategoria(WebUtils.texto(solicitud, "categoria"));
        producto.setActivo(WebUtils.marcado(solicitud, "activo"));

        String precioTexto = WebUtils.texto(solicitud, "precio").replace(',', '.');
        if (precioTexto.isEmpty()) {
            errores.put("precio", "El precio es obligatorio.");
        } else {
            try {
                producto.setPrecio(new BigDecimal(precioTexto));
            } catch (NumberFormatException ex) {
                errores.put("precio", "Escriba un precio válido, por ejemplo 45900.00.");
            }
        }

        producto.setStock(entero(solicitud, "stock", "Las existencias", errores));
        producto.setStockMinimo(entero(solicitud, "stockMinimo", "El stock mínimo", errores));

        // Combina errores de formato con las reglas de negocio (longitud,
        // categoría, código duplicado, etc.) antes de decidir si se guarda.
        productoService.validar(producto).forEach(errores::putIfAbsent);

        if (!errores.isEmpty()) {
            mostrarFormulario(solicitud, respuesta, producto, errores);
            return;
        }

        try {
            boolean esNuevo = producto.getId() == null;
            Producto guardado = productoService.guardar(producto);
            String mensaje = esNuevo
                    ? "Producto creado correctamente."
                    : "Producto actualizado correctamente.";
            Flash.exito(solicitud.getSession(), mensaje + " Código: " + guardado.getCodigo() + ".");
            WebUtils.redirigir(solicitud, respuesta, "/productos");
        } catch (ValidationException ex) {
            mostrarFormulario(solicitud, respuesta, producto, ex.getErrores());
        } catch (NotFoundException ex) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, ex.getMessage());
        }
    }

    private int entero(HttpServletRequest solicitud, String campo, String etiqueta, Map<String, String> errores) {
        String valor = WebUtils.texto(solicitud, campo);
        if (valor.isEmpty()) {
            errores.put(campo, etiqueta + " es obligatorio.");
            return 0;
        }
        try {
            int numero = Integer.parseInt(valor);
            if (numero < 0) {
                errores.put(campo, etiqueta + " no puede ser negativo.");
            }
            return numero;
        } catch (NumberFormatException ex) {
            errores.put(campo, etiqueta + " debe ser un número entero.");
            return 0;
        }
    }

    private void mostrarFormulario(HttpServletRequest solicitud, HttpServletResponse respuesta,
                                   Producto producto, Map<String, String> errores)
            throws ServletException, IOException {
        solicitud.setAttribute("producto", producto);
        solicitud.setAttribute("errores", errores);
        solicitud.setAttribute("modo", producto.getId() == null ? "crear" : "editar");
        solicitud.setAttribute("categorias", productoService.categorias());
        solicitud.setAttribute("activeNav", "productos");
        respuesta.setStatus(422);
        WebUtils.vista(solicitud, respuesta, "productos/formulario.jsp");
    }
}
