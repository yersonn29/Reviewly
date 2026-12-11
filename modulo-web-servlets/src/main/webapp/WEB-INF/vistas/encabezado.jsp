<%--
    Fragmento de encabezado. Se incluye con la directiva include en cada vista.
    La pagina que lo incluye debe declarar antes la variable "titulo".
--%>
<%@ page import="com.reviewly.web.util.Escapar" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= Escapar.html(titulo) %> | Reviewly</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<header class="encabezado">
    <a class="marca" href="<%= request.getContextPath() %>/">Reviewly</a>
    <nav>
        <a href="<%= request.getContextPath() %>/">Inicio</a>
        <a href="<%= request.getContextPath() %>/usuarios">Usuarios</a>
        <a href="<%= request.getContextPath() %>/usuarios/nuevo">Registrar</a>
        <a href="<%= request.getContextPath() %>/autenticacion">Ingresar</a>
    </nav>
</header>
<main class="contenedor">
