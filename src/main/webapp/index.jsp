<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%--
    Página de bienvenida. Redirige al panel; si no hay sesión, el filtro de
    autenticación llevará al formulario de ingreso.
--%>
<% response.sendRedirect(request.getContextPath() + "/inicio"); %>
