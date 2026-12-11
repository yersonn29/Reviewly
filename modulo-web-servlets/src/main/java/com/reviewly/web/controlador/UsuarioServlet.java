package com.reviewly.web.controlador;

import com.reviewly.web.excepcion.DatosException;
import com.reviewly.web.excepcion.RecursoNoEncontradoException;
import com.reviewly.web.modelo.Usuario;
import com.reviewly.web.repositorio.UsuarioRepositorio;
import com.reviewly.web.servicio.UsuarioServicio;
import com.reviewly.web.servicio.Validacion;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Modulo web de usuarios: registro, consulta, edicion y eliminacion.
 *
 * <p>Un solo servlet atiende el recurso y reparte el trabajo segun la ruta.
 * Esa decision evita repetir en cuatro clases la lectura de parametros y el
 * manejo de errores:</p>
 *
 * <pre>
 * GET  /usuarios              lista los usuarios
 * GET  /usuarios/nuevo        muestra el formulario de registro
 * GET  /usuarios/{id}         detalle de un usuario
 * GET  /usuarios/{id}/editar  formulario con los datos cargados
 * POST /usuarios              registra (H-01)
 * POST /usuarios/{id}         actualiza
 * POST /usuarios/{id}/eliminar elimina o bloquea
 * </pre>
 *
 * <p>El mapeo de las rutas esta en {@code WEB-INF/web.xml}.</p>
 */
public class UsuarioServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Carpeta de las vistas; el cliente no puede pedirlas directamente. */
    private static final String VISTAS = "/WEB-INF/vistas/";

    private final UsuarioServicio usuarioServicio = new UsuarioServicio(new UsuarioRepositorio());

    /**
     * Atiende las consultas: lista, formularios y detalle.
     */
    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {

        String[] partes = segmentos(peticion.getPathInfo());

        try {
            if (partes.length == 0) {
                listar(peticion, respuesta);
            } else if (partes.length == 1 && "nuevo".equals(partes[0])) {
                mostrarFormularioNuevo(peticion, respuesta);
            } else if (partes.length == 1) {
                mostrarDetalle(peticion, respuesta, entero(partes[0]));
            } else if (partes.length == 2 && "editar".equals(partes[1])) {
                mostrarFormularioEdicion(peticion, respuesta, entero(partes[0]));
            } else {
                noEncontrado(peticion, respuesta, "La ruta solicitada no existe.");
            }
        } catch (RecursoNoEncontradoException excepcion) {
            noEncontrado(peticion, respuesta, excepcion.getMessage());
        } catch (DatosException excepcion) {
            error(peticion, respuesta, excepcion);
        }
    }

    /**
     * Atiende el envio de los formularios: registrar, actualizar y eliminar.
     */
    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {

        // Los formularios viajan en UTF-8 para no perder tildes ni la enie.
        peticion.setCharacterEncoding("UTF-8");

        String[] partes = segmentos(peticion.getPathInfo());

        try {
            if (partes.length == 0) {
                registrar(peticion, respuesta);
            } else if (partes.length == 1) {
                actualizar(peticion, respuesta, entero(partes[0]));
            } else if (partes.length == 2 && "eliminar".equals(partes[1])) {
                eliminar(peticion, respuesta, entero(partes[0]));
            } else {
                noEncontrado(peticion, respuesta, "La ruta solicitada no existe.");
            }
        } catch (RecursoNoEncontradoException excepcion) {
            noEncontrado(peticion, respuesta, excepcion.getMessage());
        } catch (DatosException excepcion) {
            error(peticion, respuesta, excepcion);
        } catch (IllegalStateException excepcion) {
            // Regla de negocio: por ejemplo, eliminar una cuenta con resenas.
            respuesta.setStatus(HttpServletResponse.SC_CONFLICT);
            peticion.setAttribute("mensaje", excepcion.getMessage());
            error(peticion, respuesta, excepcion);
        }
    }

    // ------------------------------------------------------------------
    // Acciones
    // ------------------------------------------------------------------

    /** Muestra la tabla de usuarios registrados. */
    private void listar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {

        List<Usuario> usuarios = usuarioServicio.listar();
        peticion.setAttribute("usuarios", usuarios);
        peticion.getRequestDispatcher(VISTAS + "lista.jsp").forward(peticion, respuesta);
    }

    /** Prepara el formulario vacio. */
    private void mostrarFormularioNuevo(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {

        peticion.setAttribute("usuario", new Usuario());
        peticion.setAttribute("validacion", new Validacion());
        peticion.setAttribute("modo", "nuevo");
        peticion.getRequestDispatcher(VISTAS + "formulario.jsp").forward(peticion, respuesta);
    }

    /** Carga los datos actuales en el formulario de edicion. */
    private void mostrarFormularioEdicion(HttpServletRequest peticion, HttpServletResponse respuesta, int id)
            throws ServletException, IOException {

        peticion.setAttribute("usuario", usuarioServicio.consultar(id));
        peticion.setAttribute("validacion", new Validacion());
        peticion.setAttribute("modo", "editar");
        peticion.getRequestDispatcher(VISTAS + "formulario.jsp").forward(peticion, respuesta);
    }

    /** Muestra la ficha de un usuario. */
    private void mostrarDetalle(HttpServletRequest peticion, HttpServletResponse respuesta, int id)
            throws ServletException, IOException {

        peticion.setAttribute("usuario", usuarioServicio.consultar(id));
        peticion.getRequestDispatcher(VISTAS + "detalle.jsp").forward(peticion, respuesta);
    }

    /** Lee el formulario, valida y guarda el usuario nuevo (H-01). */
    private void registrar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {

        Usuario usuario = leerFormulario(peticion, 0);
        String contrasena = peticion.getParameter("contrasena");
        String confirmacion = peticion.getParameter("confirmacion");

        Validacion validacion = usuarioServicio.registrar(usuario, contrasena, confirmacion);
        if (!validacion.esValida()) {
            devolverFormulario(peticion, respuesta, usuario, validacion, "nuevo");
            return;
        }

        // Patron POST-Redirect-GET: si el usuario recarga, no se repite el insert.
        respuesta.sendRedirect(peticion.getContextPath() + "/usuarios/"
                + usuario.getIdUsuario() + "?creado=1");
    }

    /** Lee el formulario, valida y guarda los cambios. */
    private void actualizar(HttpServletRequest peticion, HttpServletResponse respuesta, int id)
            throws ServletException, IOException {

        Usuario usuario = leerFormulario(peticion, id);
        String nuevaClave = peticion.getParameter("contrasena");
        String confirmacion = peticion.getParameter("confirmacion");

        Validacion validacion = usuarioServicio.actualizar(usuario, nuevaClave, confirmacion);
        if (!validacion.esValida()) {
            devolverFormulario(peticion, respuesta, usuario, validacion, "editar");
            return;
        }

        respuesta.sendRedirect(peticion.getContextPath() + "/usuarios/" + id + "?actualizado=1");
    }

    /** Elimina la cuenta o explica por que no se puede. */
    private void eliminar(HttpServletRequest peticion, HttpServletResponse respuesta, int id)
            throws IOException, ServletException {

        usuarioServicio.eliminar(id);
        respuesta.sendRedirect(peticion.getContextPath() + "/usuarios?eliminado=" + id);
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------

    /** Copia los parametros del formulario a un objeto Usuario. */
    private Usuario leerFormulario(HttpServletRequest peticion, int id) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setNombre(peticion.getParameter("nombre"));
        usuario.setApellido(peticion.getParameter("apellido"));
        usuario.setCorreo(peticion.getParameter("correo"));
        usuario.setFotoPerfil(peticion.getParameter("fotoPerfil"));
        usuario.setEstado(peticion.getParameter("estado") == null ? "Activo" : peticion.getParameter("estado"));
        return usuario;
    }

    /** Vuelve al formulario conservando lo escrito y los mensajes de error. */
    private void devolverFormulario(HttpServletRequest peticion, HttpServletResponse respuesta,
                                    Usuario usuario, Validacion validacion, String modo)
            throws ServletException, IOException {

        respuesta.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        peticion.setAttribute("usuario", usuario);
        peticion.setAttribute("validacion", validacion);
        peticion.setAttribute("modo", modo);
        peticion.getRequestDispatcher(VISTAS + "formulario.jsp").forward(peticion, respuesta);
    }

    /** Separa el pathInfo en segmentos sin cadenas vacias. */
    private String[] segmentos(String pathInfo) {
        if (pathInfo == null || pathInfo.equals("/")) {
            return new String[0];
        }
        String limpio = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        if (limpio.endsWith("/")) {
            limpio = limpio.substring(0, limpio.length() - 1);
        }
        return limpio.isEmpty() ? new String[0] : limpio.split("/");
    }

    /**
     * Convierte un segmento de la ruta en entero.
     *
     * @throws RecursoNoEncontradoException si el texto no es un numero
     */
    private int entero(String segmento) {
        try {
            int valor = Integer.parseInt(segmento);
            if (valor <= 0) {
                throw new NumberFormatException("fuera de rango");
            }
            return valor;
        } catch (NumberFormatException excepcion) {
            throw new RecursoNoEncontradoException("El identificador '" + segmento + "' no es valido.");
        }
    }

    /** Responde 404 con una pagina entendible. */
    private void noEncontrado(HttpServletRequest peticion, HttpServletResponse respuesta, String mensaje)
            throws ServletException, IOException {

        respuesta.setStatus(HttpServletResponse.SC_NOT_FOUND);
        peticion.setAttribute("mensaje", mensaje);
        peticion.getRequestDispatcher(VISTAS + "error.jsp").forward(peticion, respuesta);
    }

    /** Responde 500 con el detalle tecnico resumido. */
    private void error(HttpServletRequest peticion, HttpServletResponse respuesta, Exception excepcion)
            throws ServletException, IOException {

        if (respuesta.getStatus() == HttpServletResponse.SC_OK) {
            respuesta.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
        if (peticion.getAttribute("mensaje") == null) {
            peticion.setAttribute("mensaje", excepcion.getMessage());
        }
        peticion.setAttribute("detalle", excepcion.getCause() == null
                ? excepcion.getClass().getSimpleName()
                : excepcion.getCause().getMessage());
        peticion.getRequestDispatcher(VISTAS + "error.jsp").forward(peticion, respuesta);
    }
}
