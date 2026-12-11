<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.reviewly.web.util.Escapar" %>
<%
    String titulo = "Iniciar sesion";
    String mensaje = (String) request.getAttribute("mensaje");
    String correo = (String) request.getAttribute("correo");
%>
<%@ include file="/WEB-INF/vistas/encabezado.jsp" %>

<div class="tarjeta" style="max-width:460px;">
    <h1>Iniciar sesion</h1>
    <p class="ayuda">Historia H-02: acceso con correo y contrasena.</p>

    <% if (mensaje != null) { %>
    <div class="aviso error"><%= Escapar.html(mensaje) %></div>
    <% } %>

    <form method="post" action="<%= request.getContextPath() %>/autenticacion" novalidate>
        <div class="campo">
            <label for="correo">Correo electronico</label>
            <input type="email" id="correo" name="correo" maxlength="100"
                   value="<%= Escapar.html(correo) %>" required>
        </div>

        <div class="campo">
            <label for="contrasena">Contrasena</label>
            <input type="password" id="contrasena" name="contrasena" maxlength="72" required>
        </div>

        <div class="acciones">
            <button class="boton" type="submit">Ingresar</button>
            <a class="boton secundario" href="<%= request.getContextPath() %>/usuarios/nuevo">Crear cuenta</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/vistas/pie.jsp" %>
