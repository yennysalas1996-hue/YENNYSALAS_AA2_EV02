<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="esEdicion" value="${modo eq 'editar'}"/>
<c:set var="pageTitle" value="${esEdicion ? 'Editar producto' : 'Nuevo producto'}"/>
<c:set var="activeNav" value="productos"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<nav class="breadcrumb" aria-label="Ruta de navegación">
    <a href="${ctx}/inicio">Panel</a>
    <span aria-hidden="true">/</span>
    <a href="${ctx}/productos">Productos</a>
    <span aria-hidden="true">/</span>
    <span aria-current="page">${esEdicion ? 'Editar' : 'Nuevo'}</span>
</nav>

<section class="page-head">
    <div>
        <p class="eyebrow">${esEdicion ? 'Actualizar registro' : 'Registro de inventario'}</p>
        <h1>${esEdicion ? 'Editar producto' : 'Nuevo producto'}</h1>
        <p class="page-subtitle">
            ${esEdicion
                ? 'Modifique la información del artículo y guarde los cambios.'
                : 'Complete los datos del artículo que desea agregar al catálogo.'}
        </p>
    </div>
</section>

<c:if test="${not empty errores}">
    <div class="alert alert-error" role="alert">
        <span class="alert-icon" aria-hidden="true">!</span>
        <div>
            <p><strong>Revise la información del formulario.</strong></p>
            <ul class="alert-list">
                <c:forEach var="error" items="${errores}">
                    <li>${fn:escapeXml(error.value)}</li>
                </c:forEach>
            </ul>
        </div>
    </div>
</c:if>

<div class="form-layout">
    <section class="card">
        <div class="card-head">
            <div>
                <h2>Información del producto</h2>
                <p>Los campos marcados con <span class="required">*</span> son obligatorios.</p>
            </div>
        </div>

        <form method="post" action="${ctx}/productos/guardar" class="form">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <c:if test="${not empty producto.id}">
                <input type="hidden" name="id" value="${producto.id}">
            </c:if>

            <div class="form-grid">
                <div class="field ${not empty errores.codigo ? 'has-error' : ''}">
                    <label for="codigo">Código <span class="required">*</span></label>
                    <input type="text" id="codigo" name="codigo" required maxlength="20"
                           pattern="[A-Za-z0-9-]{3,20}" autocomplete="off"
                           value="${fn:escapeXml(producto.codigo)}"
                           placeholder="Ejemplo: HER-015" aria-describedby="codigo-ayuda codigo-error">
                    <small class="field-help" id="codigo-ayuda">Letras, números y guiones. Se guarda en mayúsculas.</small>
                    <span class="field-error" id="codigo-error"><c:out value="${errores.codigo}"/></span>
                </div>

                <div class="field ${not empty errores.nombre ? 'has-error' : ''}">
                    <label for="nombre">Nombre del producto <span class="required">*</span></label>
                    <input type="text" id="nombre" name="nombre" required maxlength="80"
                           value="${fn:escapeXml(producto.nombre)}"
                           placeholder="Ejemplo: Taladro percutor 650 W" aria-describedby="nombre-error">
                    <span class="field-error" id="nombre-error"><c:out value="${errores.nombre}"/></span>
                </div>

                <div class="field ${not empty errores.categoria ? 'has-error' : ''}">
                    <label for="categoria">Categoría <span class="required">*</span></label>
                    <select id="categoria" name="categoria" required aria-describedby="categoria-error">
                        <option value="">Seleccione una categoría</option>
                        <c:forEach var="categoria" items="${categorias}">
                            <option value="${fn:escapeXml(categoria)}"
                                ${producto.categoria eq categoria ? 'selected' : ''}>${fn:escapeXml(categoria)}</option>
                        </c:forEach>
                    </select>
                    <span class="field-error" id="categoria-error"><c:out value="${errores.categoria}"/></span>
                </div>

                <div class="field ${not empty errores.precio ? 'has-error' : ''}">
                    <label for="precio">Precio unitario <span class="required">*</span></label>
                    <div class="input-prefix">
                        <span aria-hidden="true">$</span>
                        <input type="number" id="precio" name="precio" required min="0" max="9999999.99"
                               step="0.01" inputmode="decimal" value="${producto.precio}"
                               placeholder="0.00" aria-describedby="precio-error">
                    </div>
                    <span class="field-error" id="precio-error"><c:out value="${errores.precio}"/></span>
                </div>

                <div class="field ${not empty errores.stock ? 'has-error' : ''}">
                    <label for="stock">Existencias actuales <span class="required">*</span></label>
                    <input type="number" id="stock" name="stock" required min="0" max="1000000"
                           step="1" inputmode="numeric" value="${producto.stock}"
                           aria-describedby="stock-ayuda stock-error">
                    <small class="field-help" id="stock-ayuda">Cantidad disponible en bodega.</small>
                    <span class="field-error" id="stock-error"><c:out value="${errores.stock}"/></span>
                </div>

                <div class="field ${not empty errores.stockMinimo ? 'has-error' : ''}">
                    <label for="stockMinimo">Stock mínimo <span class="required">*</span></label>
                    <input type="number" id="stockMinimo" name="stockMinimo" required min="0" max="1000000"
                           step="1" inputmode="numeric" value="${producto.stockMinimo}"
                           aria-describedby="stock-minimo-ayuda stockMinimo-error">
                    <small class="field-help" id="stock-minimo-ayuda">Nivel a partir del cual se genera una alerta.</small>
                    <span class="field-error" id="stockMinimo-error"><c:out value="${errores.stockMinimo}"/></span>
                </div>

                <div class="field field-full ${not empty errores.descripcion ? 'has-error' : ''}">
                    <label for="descripcion">Descripción</label>
                    <textarea id="descripcion" name="descripcion" rows="3" maxlength="250"
                              placeholder="Características, presentación o uso del producto."
                              aria-describedby="descripcion-ayuda descripcion-error">${fn:escapeXml(producto.descripcion)}</textarea>
                    <small class="field-help" id="descripcion-ayuda">Máximo 250 caracteres.</small>
                    <span class="field-error" id="descripcion-error"><c:out value="${errores.descripcion}"/></span>
                </div>

                <div class="field field-full">
                    <label class="checkbox">
                        <input type="checkbox" id="activo" name="activo" value="true"
                            ${producto.activo ? 'checked' : ''}>
                        <span>
                            <strong>Producto activo</strong>
                            <small>Los productos inactivos no se incluyen en el catálogo activo.</small>
                        </span>
                    </label>
                </div>
            </div>

            <div class="form-actions">
                <a class="btn btn-ghost" href="${ctx}/productos">Cancelar</a>
                <button type="submit" class="btn btn-primary">
                    ${esEdicion ? 'Guardar cambios' : 'Registrar producto'}
                </button>
            </div>
        </form>
    </section>

    <aside class="form-aside">
        <div class="card aside-card">
            <h2>Consejos para el registro</h2>
            <ul class="check-list">
                <li>Use un código único y fácil de identificar, por ejemplo <span class="code">HER-015</span>.</li>
                <li>El stock mínimo permite detectar cuándo es momento de reponer.</li>
                <li>El precio se registra sin puntos de mil; el sistema aplica el formato.</li>
                <li>Desactive un producto cuando ya no se comercialice, en lugar de eliminarlo.</li>
            </ul>
        </div>
        <div class="card aside-card aside-note">
            <span class="aside-icon" aria-hidden="true">i</span>
            <p>Los datos se validan nuevamente en el servidor antes de guardarse en la base de datos.</p>
        </div>
    </aside>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
