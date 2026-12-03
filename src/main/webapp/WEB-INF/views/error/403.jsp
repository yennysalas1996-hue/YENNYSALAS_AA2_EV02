<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Acceso no permitido · Ferretería El Tornillo</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/img/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/estilos.css">
</head>
<body class="error-body">
<main class="error-page">
    <div class="error-card">
        <span class="error-code">403</span>
        <h1>Acceso no permitido</h1>
        <p>La solicitud no pudo validarse o no tiene permisos para realizar esta acción.</p>
        <p class="text-muted">Regrese al panel e intente nuevamente desde el formulario correspondiente.</p>
        <div class="error-actions">
            <a class="btn btn-primary" href="${ctx}/inicio">Ir al panel</a>
            <a class="btn btn-secondary" href="${ctx}/login">Iniciar sesión</a>
        </div>
    </div>
</main>
</body>
</html>
