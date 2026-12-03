package co.sena.adso.inventario.dao;

import co.sena.adso.inventario.model.FiltroProductos;
import co.sena.adso.inventario.model.Producto;
import co.sena.adso.inventario.model.ResumenInventario;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia para los productos. Permite cambiar H2 por otro
 * motor sin modificar los servlets ni la capa de servicio.
 */
public interface ProductoDAO {

    List<Producto> buscar(FiltroProductos filtro);

    long contar(FiltroProductos filtro);

    Optional<Producto> buscarPorId(long id);

    boolean existeCodigo(String codigo, Long excluirId);

    Producto crear(Producto producto);

    void actualizar(Producto producto);

    void eliminar(long id);

    ResumenInventario resumen();

    List<Producto> listarStockBajo(int limite);

    List<Producto> listarRecientes(int limite);
}
