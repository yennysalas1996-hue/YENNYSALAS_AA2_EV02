package co.sena.adso.inventario.model;

import java.util.List;

/**
 * Resultado paginado de una consulta de productos.
 */
public class PaginaProductos {

    private final List<Producto> items;
    private final int pagina;
    private final int tamano;
    private final long total;

    public PaginaProductos(List<Producto> items, int pagina, int tamano, long total) {
        this.items = items;
        this.pagina = pagina;
        this.tamano = tamano;
        this.total = total;
    }

    public List<Producto> getItems() {
        return items;
    }

    public int getPagina() {
        return pagina;
    }

    public int getTamano() {
        return tamano;
    }

    public long getTotal() {
        return total;
    }

    public int getTotalPaginas() {
        if (total == 0) {
            return 1;
        }
        return (int) Math.ceil((double) total / tamano);
    }

    public boolean isTieneAnterior() {
        return pagina > 1;
    }

    public boolean isTieneSiguiente() {
        return pagina < getTotalPaginas();
    }

    public int getPaginaAnterior() {
        return Math.max(1, pagina - 1);
    }

    public int getPaginaSiguiente() {
        return Math.min(getTotalPaginas(), pagina + 1);
    }

    public long getDesde() {
        return total == 0 ? 0 : (long) (pagina - 1) * tamano + 1;
    }

    public long getHasta() {
        return Math.min((long) pagina * tamano, total);
    }

    public boolean isVacia() {
        return items == null || items.isEmpty();
    }
}
