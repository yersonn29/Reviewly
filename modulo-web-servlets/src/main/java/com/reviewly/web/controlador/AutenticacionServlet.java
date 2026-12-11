package com.reviewly.web.controlador;

import com.reviewly.web.excepcion.DatosException;
import com.reviewly.web.modelo.Usuario;
import com.reviewly.web.repositorio.UsuarioRepositorio;
import com.reviewly.web.servicio.UsuarioServicio;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Inicio de sesion de la historia H-02.
 *
 * <pre>
 * GET  /autenticacion  muestra el formulario
 * POST /autenticacion  valida correo y contrasena
 * </pre>
 *
 * <p>La clave nunca se compara en la pagina: el servicio cifra lo que escribio
 * el usuario y lo contrasta con el valor guardado. La ruta se declara en
 * {@code WEB-INF/web.xml}.</p>
 */
public class AutenticacionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VISTAS = "/WEB-INF/vistas/";

    private final UsuarioServicio usuarioServicio = new UsuarioServicio(new UsuarioRepositorio());

    /** Muestra el formulario de ingreso. */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {

        peticion.getRequestDispatcher(VISTAS + "login.jsp").forward(peticion, respuesta);
    }

    /** Valida las credenciales y redirige al perfil o vuelve con el error. */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {

        peticion.setCharacterEncoding("UTF-8");

        String correo = peticion.getParameter("correo");
        String contrasena = peticion.getParameter("contrasena");

        try {
            Usuario usuario = usuarioServicio.autenticar(correo, contrasena);
            respuesta.sendRedirect(peticion.getContextPath() + "/usuarios/"
                    + usuario.getIdUsuario() + "?sesion=1");
        } catch (IllegalStateException | DatosException excepcion) {
            respuesta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            peticion.setAttribute("mensaje", excepcion.getMessage());
            peticion.setAttribute("correo", correo == null ? "" : correo);
            peticion.getRequestDispatcher(VISTAS + "login.jsp").forward(peticion, respuesta);
        }
    }
}
