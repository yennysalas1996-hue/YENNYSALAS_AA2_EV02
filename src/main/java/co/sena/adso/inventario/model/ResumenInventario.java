package co.sena.adso.inventario.model;

import java.math.BigDecimal;

/**
 * Totales calculados para el panel de inicio.
 */
public class ResumenInventario {

    private final long total;
    private final long activos;
    private final long inactivos;
    private final long stockBajo;
    private final BigDecimal valor;

    public ResumenInventario(long total, long activos, long inactivos, long stockBajo, BigDecimal valor) {
        this.total = total;
        this.activos = activos;
        this.inactivos = inactivos;
        this.stockBajo = stockBajo;
        this.valor = valor == null ? BigDecimal.ZERO : valor;
    }

    public long getTotal() {
        return total;
    }

    public long getActivos() {
        return activos;
    }

    public long getInactivos() {
        return inactivos;
    }

    public long getStockBajo() {
        return stockBajo;
    }

    public BigDecimal getValor() {
        return valor;
    }
}
