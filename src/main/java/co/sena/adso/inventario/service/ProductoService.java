package co.sena.adso.inventario.service;

import co.sena.adso.inventario.dao.JdbcProductoDAO;
import co.sena.adso.inventario.dao.ProductoDAO;
import co.sena.adso.inventario.model.Categorias;
import co.sena.adso.inventario.model.FiltroProductos;
import co.sena.adso.inventario.model.PaginaProductos;
import co.sena.adso.inventario.model.Producto;
import co.sena.adso.inventario.model.ResumenInventario;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Reglas de negocio del módulo de productos: validación, paginación,
 * unicidad del código y operaciones CRUD.
 */
public class ProductoService {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^[A-Z0-9-]{3,20}$");
    private static final BigDecimal PRECIO_MAXIMO = new BigDecimal("9999999.99");

    private final ProductoDAO dao;

    public ProductoService() {
        this(new JdbcProductoDAO());
    }

    public ProductoService(ProductoDAO dao) {
        this.dao = dao;
    }

    public PaginaProductos listar(FiltroProductos filtro) {
        long total = dao.contar(filtro);
        int totalPaginas = total == 0 ? 1 : (int) Math.ceil((double) total / filtro.getTamano());
        int pagina = Math.min(filtro.getPagina(), totalPaginas);
        FiltroProductos ajustado = pagina == filtro.getPagina()
                ? filtro
                : new FiltroProductos(filtro.getQ(), filtro.getCategoria(), filtro.getEstado(),
                        pagina, filtro.getTamano());
        List<Producto> items = total == 0 ? List.of() : dao.buscar(ajustado);
        return new PaginaProductos(items, pagina, filtro.getTamano(), total);
    }

    public Producto obtener(long id) throws NotFoundException {
        return dao.buscarPorId(id)
                .orElseThrow(() -> new NotFoundException("No existe un producto con el identificador " + id + "."));
    }

    public Producto guardar(Producto producto) throws ValidationException, NotFoundException {
        Map<String, String> errores = validar(producto);

        if (!errores.isEmpty()) {
            throw new ValidationException(errores);
        }

        if (producto.getId() == null) {
            return dao.crear(producto);
        }

        dao.buscarPorId(producto.getId()).orElseThrow(
                () -> new NotFoundException("El producto que intenta actualizar ya no existe."));
        dao.actualizar(producto);
        return producto;
    }

    /**
     * Normaliza y valida un producto sin guardarlo. La usa el servlet para
     * combinar los errores de formato del formulario con las reglas de negocio.
     */
    public Map<String, String> validar(Producto producto) {
        normalizar(producto);
        return validarCampos(producto);
    }

    public void eliminar(long id) throws NotFoundException {
        obtener(id);
        dao.eliminar(id);
    }

    public ResumenInventario resumen() {
        return dao.resumen();
    }

    public List<Producto> stockBajo(int limite) {
        return dao.listarStockBajo(limite);
    }

    public List<Producto> recientes(int limite) {
        return dao.listarRecientes(limite);
    }

    public List<String> categorias() {
        return Categorias.TODAS;
    }

    private void normalizar(Producto producto) {
        producto.setCodigo(textoMayusculas(producto.getCodigo()));
        producto.setNombre(texto(producto.getNombre()));
        producto.setCategoria(texto(producto.getCategoria()));
        String descripcion = texto(producto.getDescripcion());
        producto.setDescripcion(descripcion.isEmpty() ? null : descripcion);
        if (producto.getPrecio() != null) {
            producto.setPrecio(producto.getPrecio().setScale(2, RoundingMode.HALF_UP));
        }
    }

    private Map<String, String> validarCampos(Producto producto) {
        Map<String, String> errores = new LinkedHashMap<>();

        if (producto.getCodigo().isEmpty()) {
            errores.put("codigo", "El código es obligatorio.");
        } else if (!PATRON_CODIGO.matcher(producto.getCodigo()).matches()) {
            errores.put("codigo", "Use de 3 a 20 caracteres: letras, números o guiones (ejemplo: HER-001).");
        } else if (dao.existeCodigo(producto.getCodigo(), producto.getId())) {
            errores.put("codigo", "Ya existe un producto registrado con este código.");
        }

        if (producto.getNombre().isEmpty()) {
            errores.put("nombre", "El nombre es obligatorio.");
        } else if (producto.getNombre().length() < 3 || producto.getNombre().length() > 80) {
            errores.put("nombre", "El nombre debe tener entre 3 y 80 caracteres.");
        }

        if (producto.getCategoria().isEmpty()) {
            errores.put("categoria", "Seleccione una categoría.");
        } else if (!Categorias.esValida(producto.getCategoria())) {
            errores.put("categoria", "La categoría seleccionada no es válida.");
        }

        if (producto.getPrecio() == null) {
            errores.put("precio", "El precio es obligatorio.");
        } else if (producto.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            errores.put("precio", "El precio no puede ser negativo.");
        } else if (producto.getPrecio().compareTo(PRECIO_MAXIMO) > 0) {
            errores.put("precio", "El precio supera el máximo permitido.");
        }

        if (producto.getStock() < 0) {
            errores.put("stock", "Las existencias no pueden ser negativas.");
        } else if (producto.getStock() > 1_000_000) {
            errores.put("stock", "Las existencias superan el máximo permitido.");
        }

        if (producto.getStockMinimo() < 0) {
            errores.put("stockMinimo", "El stock mínimo no puede ser negativo.");
        } else if (producto.getStockMinimo() > 1_000_000) {
            errores.put("stockMinimo", "El stock mínimo supera el máximo permitido.");
        }

        if (producto.getDescripcion() != null && producto.getDescripcion().length() > 250) {
            errores.put("descripcion", "La descripción admite máximo 250 caracteres.");
        }

        return errores;
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String textoMayusculas(String valor) {
        return texto(valor).toUpperCase(java.util.Locale.ROOT);
    }

    /**
     * Se usa en pruebas para verificar que el código no cambie de semántica.
     */
    public Optional<Producto> buscarPorId(long id) {
        return dao.buscarPorId(id);
    }
}
