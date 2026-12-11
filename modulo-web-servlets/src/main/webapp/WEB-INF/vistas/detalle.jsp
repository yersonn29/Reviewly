<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.reviewly.web.modelo.Usuario" %>
<%@ page import="com.reviewly.web.util.Escapar" %>
<%@ page import="java.time.LocalDateTime" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%!
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String texto(LocalDateTime valor) {
        return valor == null ? "-" : valor.format(FORMATO);
    }
%>
<%
    Usuario usuario = (Usuario) request.getAttribute("usuario");
    String titulo = "Usuario " + usuario.getIdUsuario();
%>
<%@ include file="/WEB-INF/vistas/encabezado.jsp" %>

<% if (request.getParameter("creado") != null) { %>
<div class="aviso exito">El usuario se registro correctamente.</div>
<% } %>

<% if (request.getParameter("actualizado") != null) { %>
<div class="aviso exito">Los cambios se guardaron correctamente.</div>
<% } %>

<% if (request.getParameter("sesion") != null) { %>
<div class="aviso exito">Inicio de sesion correcto. Bienvenido, <%= Escapar.html(usuario.getNombre()) %>.</div>
<% } %>

<div class="tarjeta">
    <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
        <h1><%= Escapar.html(usuario.getNombreCompleto()) %></h1>
        <span class="etiqueta-estado <%= usuario.isActivo() ? "estado-activo" : "estado-inactivo" %>">
            <%= Escapar.html(usuario.getEstado()) %>
        </span>
    </div>

    <dl class="lista-datos">
        <div class="columnas">
            <div>
                <dt>Identificador</dt>
                <dd><%= usuario.getIdUsuario() %></dd>

                <dt>Nombre</dt>
                <dd><%= Escapar.html(usuario.getNombre()) %></dd>

                <dt>Apellido</dt>
                <dd><%= Escapar.html(usuario.getApellido()) %></dd>
            </div>
            <div>
                <dt>Correo electronico</dt>
                <dd><%= Escapar.html(usuario.getCorreo()) %></dd>

                <dt>Fecha de registro</dt>
                <dd><%= texto(usuario.getFechaRegistro()) %></dd>

                <dt>Foto de perfil</dt>
                <dd>
                    <% if (usuario.getFotoPerfil() == null || usuario.getFotoPerfil().isBlank()) { %>
                    No registrada
                    <% } else { %>
                    <%= Escapar.html(usuario.getFotoPerfil()) %>
                    <% } %>
                </dd>
            </div>
        </div>
    </dl>

    <p class="ayuda" style="margin-top:20px;">
        Por seguridad la contrasena no se muestra: se guarda cifrada con SHA-256.
    </p>

    <div class="acciones">
        <a class="boton" href="<%= request.getContextPath() %>/usuarios/<%= usuario.getIdUsuario() %>/editar">Editar</a>
        <a class="boton secundario" href="<%= request.getContextPath() %>/usuarios">Volver a la lista</a>
        <form class="en-linea" method="post"
              action="<%= request.getContextPath() %>/usuarios/<%= usuario.getIdUsuario() %>/eliminar"
              onsubmit="return confirm('Desea eliminar esta cuenta?');">
            <button class="boton peligro" type="submit">Eliminar cuenta</button>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/vistas/pie.jsp" %>
