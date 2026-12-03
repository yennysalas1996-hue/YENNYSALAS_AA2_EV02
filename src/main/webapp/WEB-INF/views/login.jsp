<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="Ingreso al sistema de gestión de inventario de la Ferretería El Tornillo.">
    <title>Ingresar · Ferretería El Tornillo</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/img/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/estilos.css">
</head>
<body class="login-body">
<main class="login-page">
    <div class="login-shell">
        <section class="login-brand" aria-label="Información del sistema">
            <div class="login-brand-top">
                <span class="brand-mark brand-mark-light" aria-hidden="true">
                    <svg viewBox="0 0 24 24" role="img" focusable="false">
                        <path d="M14.7 6.3a4.8 4.8 0 0 0-6.4 6.4L3 18l3 3 5.3-5.3a4.8 4.8 0 0 0 6.4-6.4l-2.8 2.8-2.4-.6-.6-2.4 2.8-2.8Z"/>
                    </svg>
                </span>
                <span class="brand-text brand-text-light">FerreTornillo<small>Gestión de inventario</small></span>
            </div>

            <div class="login-brand-copy">
                <p class="eyebrow eyebrow-light">SENA · Análisis y Desarrollo de Software</p>
                <h1>Todo su inventario, en un solo lugar.</h1>
                <p>Registre productos, controle existencias y detecte a tiempo los artículos que necesitan reposición.</p>
                <ul class="login-features">
                    <li><span aria-hidden="true">✓</span> Catálogo centralizado y organizado por categorías.</li>
                    <li><span aria-hidden="true">✓</span> Alertas de stock mínimo para planear compras.</li>
                    <li><span aria-hidden="true">✓</span> Búsqueda y filtros para encontrar productos rápido.</li>
                </ul>
            </div>

            <p class="login-foot">Evidencia GA7-220501096-AA2-EV02 · Módulo web con Servlets y JSP</p>
        </section>

        <section class="login-panel">
            <div class="login-card">
                <div class="login-logo" aria-hidden="true">FT</div>
                <h2>Iniciar sesión</h2>
                <p class="login-intro">Ingrese con la cuenta de administrador para gestionar el inventario.</p>

                <c:if test="${param.requerido eq '1'}">
                    <div class="alert alert-info" role="status">
                        <span class="alert-icon" aria-hidden="true">i</span>
                        <p>Debe iniciar sesión para acceder al módulo de inventario.</p>
                    </div>
                </c:if>
                <c:if test="${param.salir eq '1'}">
                    <div class="alert alert-success" role="status">
                        <span class="alert-icon" aria-hidden="true">✓</span>
                        <p>Su sesión se cerró correctamente.</p>
                    </div>
                </c:if>
                <c:if test="${not empty error}">
                    <div class="alert alert-error" role="alert">
                        <span class="alert-icon" aria-hidden="true">!</span>
                        <p>${fn:escapeXml(error)}</p>
                    </div>
                </c:if>

                <form method="post" action="${ctx}/login" class="form login-form">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

                    <div class="field">
                        <label for="correo">Correo electrónico</label>
                        <input type="email" id="correo" name="correo" required autofocus
                               autocomplete="username" maxlength="120"
                               value="${fn:escapeXml(email)}"
                               placeholder="usuario@ferreteria.co">
                    </div>

                    <div class="field">
                        <label for="clave">Contraseña</label>
                        <input type="password" id="clave" name="clave" required
                               autocomplete="current-password" maxlength="100"
                               placeholder="Escriba su contraseña">
                    </div>

                    <button type="submit" class="btn btn-primary btn-block btn-lg">Ingresar al sistema</button>
                </form>

                <div class="demo-box">
                    <strong>Acceso de demostración</strong>
                    <p>Correo: <span class="code">admin@ferreteria.co</span></p>
                    <p>Contraseña: <span class="code">Admin123*</span></p>
                </div>

                <p class="login-legal">Sistema de formación · Los datos se almacenan localmente en la base de datos H2.</p>
            </div>
        </section>
    </div>
</main>
</body>
</html>
