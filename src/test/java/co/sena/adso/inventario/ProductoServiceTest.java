package co.sena.adso.inventario;

import co.sena.adso.inventario.config.Database;
import co.sena.adso.inventario.dao.JdbcProductoDAO;
import co.sena.adso.inventario.model.FiltroProductos;
import co.sena.adso.inventario.model.PaginaProductos;
import co.sena.adso.inventario.model.Producto;
import co.sena.adso.inventario.model.ResumenInventario;
import co.sena.adso.inventario.service.NotFoundException;
import co.sena.adso.inventario.service.ProductoService;
import co.sena.adso.inventario.service.ValidationException;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoServiceTest {

    private static final String URL_PRUEBAS =
            "jdbc:h2:mem:productos_service_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";

    private ProductoService service;

    @BeforeAll
    static void crearEsquema() throws Exception {
        System.setProperty("inventario.db.url", URL_PRUEBAS);
        try (Connection conexion = Database.getConnection();
             InputStream entrada = ProductoServiceTest.class.getResourceAsStream("/db/schema.sql");
             InputStreamReader lector = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {
            RunScript.execute(conexion, lector);
        }
    }

    @BeforeEach
    void limpiarBase() throws Exception {
        try (Connection conexion = Database.getConnection();
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute("DELETE FROM productos");
        }
        service = new ProductoService(new JdbcProductoDAO());
    }

    @Test
    void creaProductoNormalizaCodigoYCalculaTotales() throws Exception {
        Producto producto = producto("her-100", "Taladro percutor", "Herramientas", "289900", 8, 3, true);

        Producto guardado = service.guardar(producto);

        assertNotNull(guardado.getId());
        assertEquals("HER-100", guardado.getCodigo());
        assertEquals(new BigDecimal("289900.00"), guardado.getPrecio());
        assertNotNull(guardado.getFechaRegistro());

        ResumenInventario resumen = service.resumen();
        assertEquals(1, resumen.getTotal());
        assertEquals(1, resumen.getActivos());
        assertEquals(0, resumen.getStockBajo());
        assertEquals(new BigDecimal("2319200.00"), resumen.getValor());
    }

    @Test
    void rechazaCodigoDuplicadoSinImportarMayusculas() throws Exception {
        service.guardar(producto("HER-001", "Martillo", "Herramientas", "45000", 5, 2, true));

        ValidationException error = assertThrows(ValidationException.class, () ->
                service.guardar(producto("her-001", "Otro martillo", "Herramientas", "50000", 2, 1, true)));

        assertTrue(error.getErrores().containsKey("codigo"));
    }

    @Test
    void permiteConservarElMismoCodigoAlEditar() throws Exception {
        Producto creado = service.guardar(
                producto("HER-001", "Martillo", "Herramientas", "45000", 5, 2, true));

        creado.setNombre("Martillo de uña 16 oz");
        creado.setStock(9);
        Producto actualizado = service.guardar(creado);

        assertEquals("Martillo de uña 16 oz", actualizado.getNombre());
        assertEquals(9, actualizado.getStock());
    }

    @Test
    void validaCamposObligatoriosYReglasDeNegocio() {
        Producto invalido = new Producto();
        invalido.setCodigo("a");
        invalido.setNombre("x");
        invalido.setCategoria("Otra");
        invalido.setPrecio(new BigDecimal("-1"));
        invalido.setStock(-5);
        invalido.setStockMinimo(-2);
        invalido.setDescripcion("x".repeat(251));

        ValidationException error = assertThrows(ValidationException.class, () -> service.guardar(invalido));

        assertTrue(error.getErrores().containsKey("codigo"));
        assertTrue(error.getErrores().containsKey("nombre"));
        assertTrue(error.getErrores().containsKey("categoria"));
        assertTrue(error.getErrores().containsKey("precio"));
        assertTrue(error.getErrores().containsKey("stock"));
        assertTrue(error.getErrores().containsKey("stockMinimo"));
        assertTrue(error.getErrores().containsKey("descripcion"));
    }

    @Test
    void buscaFiltraYPaginaResultados() throws Exception {
        for (int i = 1; i <= 7; i++) {
            service.guardar(producto("HER-" + (100 + i), "Herramienta " + i,
                    "Herramientas", "10000", 10, 2, true));
        }
        for (int i = 1; i <= 3; i++) {
            service.guardar(producto("PIN-" + (200 + i), "Pintura " + i,
                    "Pinturas", "20000", 4, 1, i != 3));
        }

        PaginaProductos primera = service.listar(new FiltroProductos("", "Herramientas", "activos", 1, 3));
        assertEquals(3, primera.getItems().size());
        assertEquals(7, primera.getTotal());
        assertEquals(3, primera.getTotalPaginas());
        assertTrue(primera.isTieneSiguiente());

        PaginaProductos busqueda = service.listar(new FiltroProductos("pintura 2", "", "todos", 1, 8));
        assertEquals(1, busqueda.getTotal());
        assertEquals("Pintura 2", busqueda.getItems().get(0).getNombre());

        PaginaProductos inactivos = service.listar(new FiltroProductos("", "", "inactivos", 1, 8));
        assertEquals(1, inactivos.getTotal());

        PaginaProductos fueraDeRango = service.listar(new FiltroProductos("", "", "todos", 99, 8));
        assertEquals(2, fueraDeRango.getPagina());
        assertEquals(10, fueraDeRango.getTotal());
    }

    @Test
    void actualizaYEliminaProducto() throws Exception {
        Producto creado = service.guardar(
                producto("PLO-010", "Llave de paso", "Plomería", "27500", 4, 6, true));

        creado.setStock(12);
        creado.setActivo(false);
        service.guardar(creado);

        Producto actualizado = service.obtener(creado.getId());
        assertEquals(12, actualizado.getStock());
        assertFalse(actualizado.isActivo());
        assertTrue(actualizado.isStockBajo() == false);

        service.eliminar(creado.getId());

        assertThrows(NotFoundException.class, () -> service.obtener(creado.getId()));
        assertEquals(0, service.resumen().getTotal());
    }

    @Test
    void listaProductosConStockBajoYRecientes() throws Exception {
        service.guardar(producto("HER-001", "Cinta métrica", "Herramientas", "23900", 3, 5, true));
        service.guardar(producto("HER-002", "Martillo", "Herramientas", "45900", 15, 5, true));
        service.guardar(producto("HER-003", "Repuesto inactivo", "Herramientas", "10000", 1, 5, false));

        List<Producto> bajo = service.stockBajo(5);
        List<Producto> recientes = service.recientes(5);

        assertEquals(1, bajo.size());
        assertEquals("Cinta métrica", bajo.get(0).getNombre());
        assertEquals(3, recientes.size());
        // El KPI de stock bajo solo cuenta productos activos, igual que el listado.
        assertEquals(1, service.resumen().getStockBajo());
        // El valor del inventario incluye todas las existencias registradas.
        assertEquals(new BigDecimal("770200.00"), service.resumen().getValor());
    }

    private Producto producto(String codigo, String nombre, String categoria, String precio,
                              int stock, int minimo, boolean activo) {
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        producto.setNombre(nombre);
        producto.setCategoria(categoria);
        producto.setPrecio(new BigDecimal(precio));
        producto.setStock(stock);
        producto.setStockMinimo(minimo);
        producto.setActivo(activo);
        producto.setDescripcion("Producto de prueba");
        return producto;
    }
}
