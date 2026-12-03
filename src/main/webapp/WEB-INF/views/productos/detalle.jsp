<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Detalle del producto"/>
<c:set var="activeNav" value="productos"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<nav class="breadcrumb" aria-label="Ruta de navegación">
    <a href="${ctx}/inicio">Panel</a>
    <span aria-hidden="true">/</span>
    <a href="${ctx}/productos">Productos</a>
    <span aria-hidden="true">/</span>
    <span aria-current="page">${fn:escapeXml(producto.codigo)}</span>
</nav>

<section class="product-hero card">
    <div class="product-hero-main">
        <span class="code code-lg">${fn:escapeXml(producto.codigo)}</span>
        <h1>${fn:escapeXml(producto.nombre)}</h1>
        <p class="page-subtitle">${fn:escapeXml(producto.categoria)} · Registrado el ${producto.fechaRegistroTexto}</p>
        <div class="badge-row">
            <span class="badge ${producto.activo ? 'badge-success' : 'badge-neutral'}">
                ${producto.activo ? 'Activo' : 'Inactivo'}
            </span>
            <c:choose>
                <c:when test="${producto.stock eq 0}">
                    <span class="badge badge-danger">Agotado</span>
                </c:when>
                <c:when test="${producto.stockBajo}">
                    <span class="badge badge-warning">Stock bajo</span>
                </c:when>
                <c:otherwise>
                    <span class="badge badge-info">Disponible</span>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
    <div class="product-hero-price">
        <span>Precio unitario</span>
        <strong>
            <fmt:formatNumber value="${producto.precio}" type="currency" currencySymbol="$"
                              minFractionDigits="0" maxFractionDigits="0"/>
        </strong>
        <small>Valor en inventario:
            <fmt:formatNumber value="${producto.valorInventario}" type="currency" currencySymbol="$"
                              minFractionDigits="0" maxFractionDigits="0"/>
        </small>
    </div>
</section>

<c:if test="${producto.stock eq 0}">
    <div class="alert alert-warning" role="status">
        <span class="alert-icon" aria-hidden="true">!</span>
        <p>Este producto está agotado. Actualice las existencias o gestione una reposición.</p>
    </div>
</c:if>

<div class="detail-layout">
    <section class="card">
        <div class="card-head">
            <div>
                <h2>Información general</h2>
                <p>Datos registrados para este artículo.</p>
            </div>
        </div>

        <div class="detail-block">
            <h3>Descripción</h3>
            <p class="detail-description">
                <c:choose>
                    <c:when test="${empty producto.descripcion}">Sin descripción registrada.</c:when>
                    <c:otherwise>${fn:escapeXml(producto.descripcion)}</c:otherwise>
                </c:choose>
            </p>
        </div>

        <dl class="detail-grid">
            <div>
                <dt>Código</dt>
                <dd><span class="code">${fn:escapeXml(producto.codigo)}</span></dd>
            </div>
            <div>
                <dt>Categoría</dt>
                <dd>${fn:escapeXml(producto.categoria)}</dd>
            </div>
            <div>
                <dt>Precio unitario</dt>
                <dd>
                    <fmt:formatNumber value="${producto.precio}" type="currency" currencySymbol="$"
                                      minFractionDigits="0" maxFractionDigits="0"/>
                </dd>
            </div>
            <div>
                <dt>Existencias</dt>
                <dd>
                    <span class="stock ${producto.stock eq 0 ? 'is-out' : (producto.stockBajo ? 'is-low' : 'is-ok')}">
                        ${producto.stock}
                    </span>
                </dd>
            </div>
            <div>
                <dt>Stock mínimo</dt>
                <dd>${producto.stockMinimo}</dd>
            </div>
            <div>
                <dt>Valor en inventario</dt>
                <dd>
                    <fmt:formatNumber value="${producto.valorInventario}" type="currency" currencySymbol="$"
                                      minFractionDigits="0" maxFractionDigits="0"/>
                </dd>
            </div>
            <div>
                <dt>Estado</dt>
                <dd>${producto.activo ? 'Activo' : 'Inactivo'}</dd>
            </div>
            <div>
                <dt>Fecha de registro</dt>
                <dd>${producto.fechaRegistroTexto}</dd>
            </div>
        </dl>
    </section>

    <aside class="detail-aside">
        <div class="card">
            <h2>Acciones</h2>
            <div class="stack">
                <a class="btn btn-primary" href="${ctx}/productos/editar?id=${producto.id}">Editar producto</a>
                <a class="btn btn-secondary" href="${ctx}/productos">Volver al listado</a>
                <form method="post" action="${ctx}/productos/eliminar"
                      data-confirm="¿Eliminar este producto? Esta acción no se puede deshacer.">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="id" value="${producto.id}">
                    <button type="submit" class="btn btn-danger btn-block">Eliminar producto</button>
                </form>
            </div>
        </div>
        <div class="card aside-note">
            <span class="aside-icon" aria-hidden="true">i</span>
            <p>Las existencias se actualizan desde el formulario de edición. El stock mínimo permite generar alertas de reposición.</p>
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
