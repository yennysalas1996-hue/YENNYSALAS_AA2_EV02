<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Página no encontrada · Ferretería El Tornillo</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/img/favicon.svg">
    <link rel="stylesheet" href="${ctx}/css/estilos.css">
</head>
<body class="error-body">
<main class="error-page">
    <div class="error-card">
        <span class="error-code">404</span>
        <h1>Página no encontrada</h1>
        <p>El recurso que busca no existe o fue movido.</p>
        <p class="text-muted">Verifique la dirección o regrese al catálogo de productos.</p>
        <div class="error-actions">
            <a class="btn btn-primary" href="${ctx}/inicio">Ir al panel</a>
            <a class="btn btn-secondary" href="${ctx}/productos">Ver productos</a>
        </div>
    </div>
</main>
</body>
</html>
