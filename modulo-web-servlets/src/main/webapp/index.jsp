<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // El encabezado incluido usa esta variable para el titulo de la pestana.
    String titulo = "Inicio";
%>
<%@ include file="/WEB-INF/vistas/encabezado.jsp" %>

<div class="tarjeta">
    <h1>Modulo web de usuarios</h1>
    <p class="ayuda">
        Modulo del proyecto <strong>Reviewly</strong> construido con servlets, JSP y JDBC
        sobre la tabla <code>usuario</code> del modelo relacional.
    </p>

    <div class="columnas">
        <div>
            <h2>Que puedes hacer</h2>
            <ul>
                <li>Registrar una cuenta con validacion de cada campo (H-01).</li>
                <li>Consultar la lista y el detalle de los usuarios.</li>
                <li>Editar los datos y cambiar la contrasena.</li>
                <li>Eliminar una cuenta, o bloquearla si ya publico resenas.</li>
                <li>Iniciar sesion con correo y contrasena (H-02).</li>
            </ul>
        </div>
        <div>
            <h2>Como se codifico</h2>
            <ul>
                <li><strong>Servlet</strong>: recibe la peticion y decide la vista.</li>
                <li><strong>Servicio</strong>: aplica las reglas y validaciones.</li>
                <li><strong>Repositorio</strong>: ejecuta el SQL con JDBC.</li>
                <li><strong>JSP</strong>: presenta la informacion al usuario.</li>
            </ul>
        </div>
    </div>

    <div class="acciones">
        <a class="boton" href="<%= request.getContextPath() %>/usuarios/nuevo">Registrar usuario</a>
        <a class="boton secundario" href="<%= request.getContextPath() %>/usuarios">Ver usuarios</a>
        <a class="boton secundario" href="<%= request.getContextPath() %>/autenticacion">Iniciar sesion</a>
    </div>
</div>

<div class="tarjeta">
    <h2>Metodos HTTP utilizados</h2>
    <table>
        <thead>
        <tr>
            <th>Metodo</th>
            <th>Ruta</th>
            <th>Uso</th>
        </tr>
        </thead>
        <tbody>
        <tr><td>GET</td><td>/usuarios</td><td>Consulta la lista de usuarios</td></tr>
        <tr><td>GET</td><td>/usuarios/nuevo</td><td>Muestra el formulario de registro</td></tr>
        <tr><td>GET</td><td>/usuarios/&#123;id&#125;</td><td>Consulta el detalle de una cuenta</td></tr>
        <tr><td>POST</td><td>/usuarios</td><td>Guarda el usuario nuevo</td></tr>
        <tr><td>POST</td><td>/usuarios/&#123;id&#125;</td><td>Actualiza los datos</td></tr>
        <tr><td>POST</td><td>/usuarios/&#123;id&#125;/eliminar</td><td>Elimina la cuenta</td></tr>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/vistas/pie.jsp" %>
