<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.reviewly.web.util.Escapar" %>
<%@ page isErrorPage="false" %>
<%
    String titulo = "Error";
    String mensaje = (String) request.getAttribute("mensaje");
    String detalle = (String) request.getAttribute("detalle");
    Object codigo = request.getAttribute("javax.servlet.error.status_code");
    if (mensaje == null) {
        mensaje = "No se pudo completar la operacion.";
    }
    if (codigo != null) {
        detalle = (detalle == null || detalle.isBlank())
                ? "Codigo HTTP " + codigo
                : detalle;
    }
%>
<%@ include file="/WEB-INF/vistas/encabezado.jsp" %>

<div class="tarjeta">
    <h1>Ocurrio un problema</h1>

    <div class="aviso error"><%= Escapar.html(mensaje) %></div>

    <% if (detalle != null && !detalle.isBlank()) { %>
    <p class="ayuda">Detalle tecnico: <%= Escapar.html(detalle) %></p>
    <% } %>

    <p class="ayuda">
        Si el mensaje menciona la base de datos, revise que el servidor MySQL este
        encendido y que exista la base <code>reviewly</code> con la tabla
        <code>usuario</code> (script <code>sql/usuario.sql</code>).
    </p>

    <div class="acciones">
        <a class="boton" href="<%= request.getContextPath() %>/usuarios">Ir a la lista de usuarios</a>
        <a class="boton secundario" href="<%= request.getContextPath() %>/">Volver al inicio</a>
    </div>
</div>

<%@ include file="/WEB-INF/vistas/pie.jsp" %>
