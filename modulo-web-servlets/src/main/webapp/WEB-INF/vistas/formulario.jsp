<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.reviewly.web.modelo.Usuario" %>
<%@ page import="com.reviewly.web.servicio.Validacion" %>
<%@ page import="com.reviewly.web.util.Escapar" %>
<%!
    // Funciones de apoyo para no repetir la misma logica en cada campo.
    private String clase(Validacion validacion, String campo) {
        return validacion.get(campo).isEmpty() ? "campo" : "campo con-error";
    }

    private String mensaje(Validacion validacion, String campo) {
        String texto = validacion.get(campo);
        return texto.isEmpty() ? "" : "<span class=\"mensaje-error\">" + Escapar.html(texto) + "</span>";
    }
%>
<%
    Usuario usuario = (Usuario) request.getAttribute("usuario");
    Validacion validacion = (Validacion) request.getAttribute("validacion");
    String modo = (String) request.getAttribute("modo");
    boolean esEdicion = "editar".equals(modo);
    String titulo = esEdicion ? "Editar usuario" : "Registrar usuario";
    String accion = esEdicion
            ? request.getContextPath() + "/usuarios/" + usuario.getIdUsuario()
            : request.getContextPath() + "/usuarios";
%>
<%@ include file="/WEB-INF/vistas/encabezado.jsp" %>

<div class="tarjeta">
    <h1><%= esEdicion ? "Editar usuario" : "Registrar usuario" %></h1>
    <p class="ayuda">
        <%= esEdicion
                ? "Modifique los datos y guarde los cambios. Deje la contrasena vacia si no desea cambiarla."
                : "Los campos marcados con asterisco son obligatorios (historia H-01)." %>
    </p>

    <% if (!validacion.esValida()) { %>
    <div class="aviso error">
        El formulario tiene <%= validacion.cantidad() %> error(es). Corrija los campos marcados.
    </div>
    <% } %>

    <form method="post" action="<%= accion %>" novalidate>
        <div class="<%= clase(validacion, "nombre") %>">
            <label for="nombre">Nombre *</label>
            <input type="text" id="nombre" name="nombre" maxlength="50"
                   value="<%= Escapar.html(usuario.getNombre()) %>">
            <%= mensaje(validacion, "nombre") %>
        </div>

        <div class="<%= clase(validacion, "apellido") %>">
            <label for="apellido">Apellido *</label>
            <input type="text" id="apellido" name="apellido" maxlength="50"
                   value="<%= Escapar.html(usuario.getApellido()) %>">
            <%= mensaje(validacion, "apellido") %>
        </div>

        <div class="<%= clase(validacion, "correo") %>">
            <label for="correo">Correo electronico *</label>
            <input type="email" id="correo" name="correo" maxlength="100"
                   value="<%= Escapar.html(usuario.getCorreo()) %>">
            <%= mensaje(validacion, "correo") %>
        </div>

        <div class="<%= clase(validacion, "contrasena") %>">
            <label for="contrasena">
                Contrasena <%= esEdicion ? "" : "*" %>
            </label>
            <input type="password" id="contrasena" name="contrasena" maxlength="72"
                   autocomplete="new-password"
                   placeholder="<%= esEdicion ? "Dejar vacia para conservarla" : "Minimo 8 caracteres, con letras y numeros" %>">
            <%= mensaje(validacion, "contrasena") %>
        </div>

        <div class="<%= clase(validacion, "confirmacion") %>">
            <label for="confirmacion">Confirmar contrasena <%= esEdicion ? "" : "*" %></label>
            <input type="password" id="confirmacion" name="confirmacion" maxlength="72"
                   autocomplete="new-password">
            <%= mensaje(validacion, "confirmacion") %>
        </div>

        <div class="<%= clase(validacion, "fotoPerfil") %>">
            <label for="fotoPerfil">Foto de perfil (opcional)</label>
            <input type="text" id="fotoPerfil" name="fotoPerfil" maxlength="255"
                   placeholder="https://..."
                   value="<%= Escapar.html(usuario.getFotoPerfil()) %>">
            <%= mensaje(validacion, "fotoPerfil") %>
        </div>

        <% if (esEdicion) { %>
        <div class="<%= clase(validacion, "estado") %>">
            <label for="estado">Estado de la cuenta *</label>
            <select id="estado" name="estado">
                <option value="Activo" <%= "Activo".equals(usuario.getEstado()) ? "selected" : "" %>>Activo</option>
                <option value="Inactivo" <%= "Inactivo".equals(usuario.getEstado()) ? "selected" : "" %>>Inactivo</option>
            </select>
            <%= mensaje(validacion, "estado") %>
        </div>
        <% } %>

        <div class="acciones">
            <button class="boton" type="submit">
                <%= esEdicion ? "Guardar cambios" : "Registrar usuario" %>
            </button>
            <a class="boton secundario" href="<%= request.getContextPath() %>/usuarios">Cancelar</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/vistas/pie.jsp" %>
