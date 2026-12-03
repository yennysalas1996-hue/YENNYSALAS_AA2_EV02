<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Panel"/>
<c:set var="activeNav" value="inicio"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<section class="page-head">
    <div>
        <p class="eyebrow">Resumen general</p>
        <h1>Hola, ${fn:escapeXml(sessionScope.usuario.nombre)}</h1>
        <p class="page-subtitle">Este es el estado actual del inventario de la ferretería.</p>
    </div>
    <div class="head-actions">
        <a class="btn btn-secondary" href="${ctx}/productos">Ver catálogo</a>
        <a class="btn btn-primary" href="${ctx}/productos/nuevo">+ Nuevo producto</a>
    </div>
</section>

<section class="kpi-grid" aria-label="Indicadores del inventario">
    <article class="kpi">
        <span class="kpi-icon kpi-icon-green" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M21 8 12 3 3 8v8l9 5 9-5V8Zm-9 2.8L5.6 7.5 12 4l6.4 3.5L12 10.8Zm-7 1.4 6 3.3v5.3l-6-3.3v-5.3Zm8 8.6v-5.3l6-3.3v5.3l-6 3.3Z"/></svg>
        </span>
        <div>
            <span class="kpi-label">Productos activos</span>
            <strong class="kpi-value">${resumen.activos}</strong>
            <span class="kpi-meta">de ${resumen.total} registrados</span>
        </div>
    </article>
    <article class="kpi">
        <span class="kpi-icon kpi-icon-amber" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M12 2 1 21h22L12 2Zm0 5.2 7.2 12.3H4.8L12 7.2ZM11 10v5h2v-5h-2Zm0 6.4v2h2v-2h-2Z"/></svg>
        </span>
        <div>
            <span class="kpi-label">Stock bajo</span>
            <strong class="kpi-value">${resumen.stockBajo}</strong>
            <span class="kpi-meta">productos por reponer</span>
        </div>
    </article>
    <article class="kpi">
        <span class="kpi-icon kpi-icon-blue" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M12 1a11 11 0 1 0 0 22 11 11 0 0 0 0-22Zm0 2a9 9 0 1 1 0 18 9 9 0 0 1 0-18Zm-1 3v1.2c-1.7.3-3 1.4-3 2.9 0 1.7 1.5 2.5 3.4 3 1.6.4 2 .7 2 1.4 0 .7-.7 1.2-1.8 1.2-1.2 0-2.1-.5-2.8-1.2l-1.4 1.5c.9 1 2.1 1.6 3.6 1.8V19h2v-1.2c1.9-.3 3.2-1.5 3.2-3.2 0-1.9-1.5-2.6-3.5-3.1-1.5-.4-1.9-.7-1.9-1.3 0-.7.6-1.1 1.6-1.1 1 0 1.9.4 2.6 1l1.2-1.6c-.8-.7-1.8-1.2-3.2-1.4V6h-2Z"/></svg>
        </span>
        <div>
            <span class="kpi-label">Valor del inventario</span>
            <strong class="kpi-value kpi-value-small">
                <fmt:formatNumber value="${resumen.valor}" type="currency" currencySymbol="$"
                                  minFractionDigits="0" maxFractionDigits="0"/>
            </strong>
            <span class="kpi-meta">precio por existencias</span>
        </div>
    </article>
    <article class="kpi">
        <span class="kpi-icon kpi-icon-slate" aria-hidden="true">
            <svg viewBox="0 0 24 24"><path d="M6 2v4H4v16h16V6h-2V2h-2v4H8V2H6Zm-1 8h14v10H5V10Zm2 2v2h2v-2H7Zm4 0v2h2v-2h-2Zm4 0v2h2v-2h-2Z"/></svg>
        </span>
        <div>
            <span class="kpi-label">Productos inactivos</span>
            <strong class="kpi-value">${resumen.inactivos}</strong>
            <span class="kpi-meta">fuera del catálogo activo</span>
        </div>
    </article>
</section>

<div class="dashboard-grid">
    <section class="card">
        <div class="card-head">
            <div>
                <h2>Stock bajo</h2>
                <p>Productos que alcanzaron o están por debajo del mínimo.</p>
            </div>
            <a class="link-arrow" href="${ctx}/productos?estado=activos">Ver catálogo <span aria-hidden="true">→</span></a>
        </div>
        <c:choose>
            <c:when test="${empty stockBajo}">
                <div class="empty-state compact">
                    <span class="empty-icon" aria-hidden="true">✓</span>
                    <h3>Todo en orden</h3>
                    <p>No hay productos por debajo del stock mínimo.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr>
                            <th scope="col">Producto</th>
                            <th scope="col" class="right">Stock</th>
                            <th scope="col" class="right">Mínimo</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${stockBajo}">
                            <tr>
                                <td>
                                    <a class="product-link" href="${ctx}/productos/detalle?id=${p.id}">
                                        ${fn:escapeXml(p.nombre)}
                                    </a>
                                    <small class="table-sub">${fn:escapeXml(p.codigo)} · ${fn:escapeXml(p.categoria)}</small>
                                </td>
                                <td class="right">
                                    <span class="stock ${p.stock eq 0 ? 'is-out' : 'is-low'}">${p.stock}</span>
                                </td>
                                <td class="right text-muted">${p.stockMinimo}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="card">
        <div class="card-head">
            <div>
                <h2>Últimos registros</h2>
                <p>Los productos agregados o modificados recientemente.</p>
            </div>
            <a class="link-arrow" href="${ctx}/productos">Ver todos <span aria-hidden="true">→</span></a>
        </div>
        <c:choose>
            <c:when test="${empty recientes}">
                <div class="empty-state compact">
                    <span class="empty-icon" aria-hidden="true">□</span>
                    <h3>Sin registros</h3>
                    <p>Cree el primer producto del inventario.</p>
                </div>
            </c:when>
            <c:otherwise>
                <ul class="activity-list">
                    <c:forEach var="p" items="${recientes}">
                        <li>
                            <span class="activity-dot ${p.activo ? '' : 'is-muted'}" aria-hidden="true"></span>
                            <div class="activity-body">
                                <a class="product-link" href="${ctx}/productos/detalle?id=${p.id}">
                                    ${fn:escapeXml(p.nombre)}
                                </a>
                                <small>${fn:escapeXml(p.codigo)} · ${p.fechaRegistroTexto}</small>
                            </div>
                            <span class="activity-price">
                                <fmt:formatNumber value="${p.precio}" type="currency" currencySymbol="$"
                                                  minFractionDigits="0" maxFractionDigits="0"/>
                            </span>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<section class="quick-actions">
    <div class="quick-actions-head">
        <h2>Acciones rápidas</h2>
        <p>Atajos para las tareas frecuentes del inventario.</p>
    </div>
    <div class="quick-grid">
        <a class="quick-card" href="${ctx}/productos/nuevo">
            <span class="quick-icon" aria-hidden="true">+</span>
            <strong>Registrar producto</strong>
            <small>Agregue un nuevo artículo al catálogo.</small>
        </a>
        <a class="quick-card" href="${ctx}/productos?estado=activos">
            <span class="quick-icon" aria-hidden="true">≡</span>
            <strong>Consultar catálogo</strong>
            <small>Busque, filtre y revise existencias.</small>
        </a>
        <a class="quick-card" href="${ctx}/productos?estado=inactivos">
            <span class="quick-icon" aria-hidden="true">◌</span>
            <strong>Productos inactivos</strong>
            <small>Revise los artículos fuera del catálogo.</small>
        </a>
    </div>
</section>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
