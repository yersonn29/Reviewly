<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.reviewly.web.modelo.Usuario" %>
<%@ page import="com.reviewly.web.util.Escapar" %>
<%@ page import="java.time.LocalDateTime" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="java.util.List" %>
<%!
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String fecha(LocalDateTime valor) {
        return valor == null ? "-" : valor.format(FORMATO_FECHA);
    }
%>
<%
    List<Usuario> usuarios = (List<Usuario>) request.getAttribute("usuarios");
    String titulo = "Usuarios";
%>
<%@ include file="/WEB-INF/vistas/encabezado.jsp" %>

<% if (request.getParameter("eliminado") != null) { %>
<div class="aviso exito">La cuenta se elimino correctamente.</div>
<% } %>

<div class="tarjeta">
    <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
        <h1>Usuarios registrados</h1>
        <a class="boton" href="<%= request.getContextPath() %>/usuarios/nuevo">Registrar usuario</a>
    </div>

    <% if (usuarios == null || usuarios.isEmpty()) { %>
    <p class="ayuda">Todavia no hay usuarios registrados. Use el boton para crear el primero.</p>
    <% } else { %>
    <table>
        <thead>
        <tr>
            <th>Id</th>
            <th>Nombre</th>
            <th>Correo</th>
            <th>Estado</th>
            <th>Registro</th>
            <th>Acciones</th>
        </tr>
        </thead>
        <tbody>
        <% for (Usuario usuario : usuarios) { %>
        <tr>
            <td><%= usuario.getIdUsuario() %></td>
            <td><%= Escapar.html(usuario.getNombreCompleto()) %></td>
            <td><%= Escapar.html(usuario.getCorreo()) %></td>
            <td>
                <span class="etiqueta-estado <%= usuario.isActivo() ? "estado-activo" : "estado-inactivo" %>">
                    <%= Escapar.html(usuario.getEstado()) %>
                </span>
            </td>
            <td><%= fecha(usuario.getFechaRegistro()) %></td>
            <td>
                <a href="<%= request.getContextPath() %>/usuarios/<%= usuario.getIdUsuario() %>">Ver</a>
                &middot;
                <a href="<%= request.getContextPath() %>/usuarios/<%= usuario.getIdUsuario() %>/editar">Editar</a>
                &middot;
                <form class="en-linea" method="post"
                      action="<%= request.getContextPath() %>/usuarios/<%= usuario.getIdUsuario() %>/eliminar"
                      onsubmit="return confirm('Desea eliminar la cuenta de <%= Escapar.html(usuario.getNombreCompleto()).replace("'", "") %>?');">
                    <button type="submit"
                            style="background:none;border:none;color:#b03a2e;cursor:pointer;padding:0;font-size:14px;text-decoration:underline;">
                        Eliminar
                    </button>
                </form>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <p class="ayuda" style="margin-top:14px;">
        Total de registros: <strong><%= usuarios.size() %></strong>
    </p>
    <% } %>
</div>

<%@ include file="/WEB-INF/vistas/pie.jsp" %>
