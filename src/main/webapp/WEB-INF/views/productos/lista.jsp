<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Productos"/>
<c:set var="activeNav" value="productos"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<section class="page-head">
    <div>
        <p class="eyebrow">Catálogo</p>
        <h1>Productos</h1>
        <p class="page-subtitle">Consulte, filtre y administre los artículos del inventario.</p>
    </div>
    <div class="head-actions">
        <a class="btn btn-primary" href="${ctx}/productos/nuevo">+ Nuevo producto</a>
    </div>
</section>

<section class="mini-stats" aria-label="Resumen del catálogo">
    <div class="mini-stat">
        <span>Total registrados</span>
        <strong>${resumen.total}</strong>
    </div>
    <div class="mini-stat">
        <span>Activos</span>
        <strong>${resumen.activos}</strong>
    </div>
    <div class="mini-stat mini-stat-alert">
        <span>Stock bajo</span>
        <strong>${resumen.stockBajo}</strong>
    </div>
    <div class="mini-stat">
        <span>Valor del inventario</span>
        <strong>
            <fmt:formatNumber value="${resumen.valor}" type="currency" currencySymbol="$"
                              minFractionDigits="0" maxFractionDigits="0"/>
        </strong>
    </div>
</section>

<form class="toolbar" method="get" action="${ctx}/productos" role="search">
    <div class="toolbar-field toolbar-search">
        <label for="q">Buscar</label>
        <input type="search" id="q" name="q" value="${fn:escapeXml(filtro.q)}"
               placeholder="Código, nombre o descripción" maxlength="80">
    </div>
    <div class="toolbar-field">
        <label for="categoria">Categoría</label>
        <select id="categoria" name="categoria">
            <option value="">Todas las categorías</option>
            <c:forEach var="categoria" items="${categorias}">
                <option value="${fn:escapeXml(categoria)}"
                    ${filtro.categoria eq categoria ? 'selected' : ''}>${fn:escapeXml(categoria)}</option>
            </c:forEach>
        </select>
    </div>
    <div class="toolbar-field">
        <label for="estado">Estado</label>
        <select id="estado" name="estado">
            <option value="todos" ${filtro.estado eq 'todos' ? 'selected' : ''}>Todos</option>
            <option value="activos" ${filtro.estado eq 'activos' ? 'selected' : ''}>Activos</option>
            <option value="inactivos" ${filtro.estado eq 'inactivos' ? 'selected' : ''}>Inactivos</option>
        </select>
    </div>
    <div class="toolbar-actions">
        <button type="submit" class="btn btn-primary">Filtrar</button>
        <a class="btn btn-ghost" href="${ctx}/productos">Limpiar</a>
    </div>
</form>

<section class="card table-card">
    <div class="card-head">
        <div>
            <h2>Listado de productos</h2>
            <p>
                <c:choose>
                    <c:when test="${pagina.total eq 0}">No se encontraron resultados.</c:when>
                    <c:otherwise>
                        Mostrando ${pagina.desde}–${pagina.hasta} de ${pagina.total} productos.
                    </c:otherwise>
                </c:choose>
            </p>
        </div>
        <c:if test="${filtro.hayFiltros}">
            <span class="filter-tag">Filtros aplicados</span>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${pagina.vacia}">
            <div class="empty-state">
                <span class="empty-icon" aria-hidden="true">⌕</span>
                <h3>Sin productos para mostrar</h3>
                <p>
                    <c:choose>
                        <c:when test="${filtro.hayFiltros}">
                            No hay coincidencias con los filtros seleccionados. Pruebe con otros criterios.
                        </c:when>
                        <c:otherwise>
                            El catálogo está vacío. Registre el primer producto para comenzar.
                        </c:otherwise>
                    </c:choose>
                </p>
                <c:choose>
                    <c:when test="${filtro.hayFiltros}">
                        <a class="btn btn-secondary" href="${ctx}/productos">Quitar filtros</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-primary" href="${ctx}/productos/nuevo">+ Nuevo producto</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="table">
                    <caption class="sr-only">Productos registrados en el inventario</caption>
                    <thead>
                    <tr>
                        <th scope="col">Código</th>
                        <th scope="col">Producto</th>
                        <th scope="col" class="right">Precio</th>
                        <th scope="col">Existencias</th>
                        <th scope="col">Estado</th>
                        <th scope="col" class="right">Acciones</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="p" items="${pagina.items}">
                        <tr>
                            <td><span class="code">${fn:escapeXml(p.codigo)}</span></td>
                            <td>
                                <a class="product-link" href="${ctx}/productos/detalle?id=${p.id}">
                                    ${fn:escapeXml(p.nombre)}
                                </a>
                                <small class="table-sub">${fn:escapeXml(p.categoria)}</small>
                            </td>
                            <td class="right nowrap">
                                <fmt:formatNumber value="${p.precio}" type="currency" currencySymbol="$"
                                                  minFractionDigits="0" maxFractionDigits="0"/>
                            </td>
                            <td>
                                <span class="stock ${p.stock eq 0 ? 'is-out' : (p.stockBajo ? 'is-low' : 'is-ok')}">
                                    ${p.stock}
                                </span>
                                <small class="table-sub">mínimo ${p.stockMinimo}</small>
                            </td>
                            <td>
                                <span class="badge ${p.activo ? 'badge-success' : 'badge-neutral'}">
                                    ${p.activo ? 'Activo' : 'Inactivo'}
                                </span>
                            </td>
                            <td class="right">
                                <div class="action-group">
                                    <a class="btn btn-ghost btn-sm" href="${ctx}/productos/detalle?id=${p.id}">Ver</a>
                                    <a class="btn btn-secondary btn-sm" href="${ctx}/productos/editar?id=${p.id}">Editar</a>
                                    <form method="post" action="${ctx}/productos/eliminar"
                                          data-confirm="¿Eliminar este producto? Esta acción no se puede deshacer.">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${p.id}">
                                        <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <c:if test="${pagina.totalPaginas gt 1}">
                <nav class="pagination" aria-label="Paginación de productos">
                    <div class="pagination-info">
                        Página ${pagina.pagina} de ${pagina.totalPaginas}
                    </div>
                    <div class="pagination-actions">
                        <c:url var="urlAnterior" value="/productos">
                            <c:param name="q" value="${filtro.q}"/>
                            <c:param name="categoria" value="${filtro.categoria}"/>
                            <c:param name="estado" value="${filtro.estado}"/>
                            <c:param name="pagina" value="${pagina.paginaAnterior}"/>
                        </c:url>
                        <c:choose>
                            <c:when test="${pagina.tieneAnterior}">
                                <a class="btn btn-secondary btn-sm" href="${urlAnterior}">← Anterior</a>
                            </c:when>
                            <c:otherwise>
                                <span class="btn btn-secondary btn-sm is-disabled" aria-disabled="true">← Anterior</span>
                            </c:otherwise>
                        </c:choose>

                        <c:url var="urlSiguiente" value="/productos">
                            <c:param name="q" value="${filtro.q}"/>
                            <c:param name="categoria" value="${filtro.categoria}"/>
                            <c:param name="estado" value="${filtro.estado}"/>
                            <c:param name="pagina" value="${pagina.paginaSiguiente}"/>
                        </c:url>
                        <c:choose>
                            <c:when test="${pagina.tieneSiguiente}">
                                <a class="btn btn-secondary btn-sm" href="${urlSiguiente}">Siguiente →</a>
                            </c:when>
                            <c:otherwise>
                                <span class="btn btn-secondary btn-sm is-disabled" aria-disabled="true">Siguiente →</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </nav>
            </c:if>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
