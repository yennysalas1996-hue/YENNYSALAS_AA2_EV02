<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error del servidor · Ferretería El Tornillo</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/img/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/estilos.css">
</head>
<body class="error-body">
<main class="error-page">
    <div class="error-card">
        <span class="error-code">500</span>
        <h1>Ocurrió un error inesperado</h1>
        <p>El servidor no pudo completar la operación.</p>
        <p class="text-muted">Intente nuevamente. Si el problema continúa, revise el registro de la aplicación.</p>
        <div class="error-actions">
            <a class="btn btn-primary" href="${ctx}/inicio">Volver al panel</a>
            <a class="btn btn-secondary" href="${ctx}/productos">Ver productos</a>
        </div>
    </div>
</main>
</body>
</html>
