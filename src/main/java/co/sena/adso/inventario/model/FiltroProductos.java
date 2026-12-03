package co.sena.adso.inventario.model;

/**
 * Parametros de busqueda y paginacion del listado de productos.
 */
public class FiltroProductos {

    public static final int TAMANO_PAGINA = 8;

    private final String q;
    private final String categoria;
    private final String estado;
    private final int pagina;
    private final int tamano;

    public FiltroProductos(String q, String categoria, String estado, int pagina, int tamano) {
        this.q = limpiar(q);
        this.categoria = limpiar(categoria);
        this.estado = normalizarEstado(estado);
        this.pagina = Math.max(1, pagina);
        this.tamano = tamano <= 0 ? TAMANO_PAGINA : Math.min(tamano, 50);
    }

    public static FiltroProductos porDefecto() {
        return new FiltroProductos(null, null, null, 1, TAMANO_PAGINA);
    }

    private static String limpiar(String valor) {
        if (valor == null) {
            return "";
        }
        String texto = valor.trim();
        return texto.isEmpty() ? "" : texto;
    }

    private static String normalizarEstado(String estado) {
        if ("activos".equalsIgnoreCase(estado) || "inactivos".equalsIgnoreCase(estado)) {
            return estado.toLowerCase();
        }
        return "todos";
    }

    public String getQ() {
        return q;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getEstado() {
        return estado;
    }

    public int getPagina() {
        return pagina;
    }

    public int getTamano() {
        return tamano;
    }

    public int getOffset() {
        return (pagina - 1) * tamano;
    }

    public boolean isHayFiltros() {
        return !q.isEmpty() || !categoria.isEmpty() || !"todos".equals(estado);
    }
}
