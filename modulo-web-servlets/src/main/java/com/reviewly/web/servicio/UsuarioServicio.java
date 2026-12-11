package com.reviewly.web.servicio;

import com.reviewly.web.excepcion.RecursoNoEncontradoException;
import com.reviewly.web.modelo.Usuario;
import com.reviewly.web.repositorio.UsuarioRepositorio;
import com.reviewly.web.seguridad.ClaveUtil;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Reglas de negocio del usuario.
 *
 * <p>Concentra las validaciones de la historia H-01 (registro) y H-02 (inicio de
 * sesion) para que los servlets solo se ocupen de leer la peticion y decidir a
 * que pagina ir.</p>
 */
public class UsuarioServicio {

    /** Correo: algo@dominio.algo, sin espacios. */
    private static final Pattern CORREO_VALIDO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /** Nombre y apellido: letras, tildes, espacios, punto, apostrofo y guion. */
    private static final Pattern NOMBRE_VALIDO =
            Pattern.compile("^[\\p{L}][\\p{L} .'\\-]{1,49}$");

    /** Direccion web que empieza por http o https. */
    private static final Pattern URL_VALIDA =
            Pattern.compile("^https?://\\S+$");

    private static final int CLAVE_MINIMA = 8;
    private static final int CLAVE_MAXIMA = 72;

    private final UsuarioRepositorio usuarioRepositorio;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /**
     * Valida los datos de un registro nuevo.
     *
     * @param usuario      datos del formulario
     * @param contrasena   clave escrita
     * @param confirmacion repeticion de la clave
     * @return la validacion con los errores encontrados
     */
    public Validacion validarRegistro(Usuario usuario, String contrasena, String confirmacion) {
        Validacion validacion = new Validacion();
        validarNombre(validacion, usuario.getNombre(), "nombre", "El nombre");
        validarNombre(validacion, usuario.getApellido(), "apellido", "El apellido");
        validarCorreo(validacion, usuario.getCorreo(), 0);
        validarClave(validacion, contrasena, confirmacion);
        validarFoto(validacion, usuario.getFotoPerfil());
        return validacion;
    }

    /**
     * Valida los datos de una edicion. La clave solo se revisa si llega escrita.
     *
     * @param usuario      datos editados
     * @param nuevaClave   clave nueva; puede venir vacia
     * @param confirmacion repeticion de la clave nueva
     * @return la validacion con los errores encontrados
     */
    public Validacion validarEdicion(Usuario usuario, String nuevaClave, String confirmacion) {
        Validacion validacion = new Validacion();
        validarNombre(validacion, usuario.getNombre(), "nombre", "El nombre");
        validarNombre(validacion, usuario.getApellido(), "apellido", "El apellido");
        validarCorreo(validacion, usuario.getCorreo(), usuario.getIdUsuario());
        validarFoto(validacion, usuario.getFotoPerfil());
        validarEstado(validacion, usuario.getEstado());

        boolean escribioClave = nuevaClave != null && !nuevaClave.isBlank();
        if (escribioClave) {
            validarClave(validacion, nuevaClave, confirmacion);
        }
        return validacion;
    }

    /**
     * Registra un usuario despues de validar.
     *
     * @param usuario      datos del formulario
     * @param contrasena   clave en texto plano
     * @param confirmacion repeticion de la clave
     * @return la validacion; si es valida trae tambien el identificador creado
     */
    public Validacion registrar(Usuario usuario, String contrasena, String confirmacion) {
        Validacion validacion = validarRegistro(usuario, contrasena, confirmacion);
        if (!validacion.esValida()) {
            return validacion;
        }

        usuario.setContrasena(ClaveUtil.cifrar(contrasena));
        usuario.setEstado("Activo");
        int id = usuarioRepositorio.insertar(usuario);
        usuario.setIdUsuario(id);
        return validacion;
    }

    /**
     * Actualiza un usuario existente.
     *
     * @param usuario      datos editados, con el identificador cargado
     * @param nuevaClave   clave nueva; vacia cuando no se cambia
     * @param confirmacion repeticion de la clave nueva
     * @return la validacion; si es valida, los cambios ya quedaron guardados
     */
    public Validacion actualizar(Usuario usuario, String nuevaClave, String confirmacion) {
        consultar(usuario.getIdUsuario());
        Validacion validacion = validarEdicion(usuario, nuevaClave, confirmacion);
        if (!validacion.esValida()) {
            return validacion;
        }

        usuario.setContrasena(
                nuevaClave == null || nuevaClave.isBlank() ? null : ClaveUtil.cifrar(nuevaClave));
        usuarioRepositorio.actualizar(usuario);
        return validacion;
    }

    /**
     * Elimina una cuenta solo si no tiene resenas publicadas.
     *
     * @param idUsuario identificador del usuario
     * @throws IllegalStateException cuando el usuario ya publico resenas
     */
    public void eliminar(int idUsuario) {
        Usuario usuario = consultar(idUsuario);
        int resenas = usuarioRepositorio.contarResenas(idUsuario);
        if (resenas > 0) {
            throw new IllegalStateException(
                    "La cuenta de " + usuario.getNombreCompleto() + " tiene " + resenas
                            + " resena(s). Para conservar el historial se bloquea en lugar de eliminarla.");
        }
        usuarioRepositorio.eliminar(idUsuario);
    }

    /**
     * Busca un usuario y falla si no existe.
     *
     * @param idUsuario identificador
     * @return el usuario encontrado
     */
    public Usuario consultar(int idUsuario) {
        return usuarioRepositorio.buscarPorId(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un usuario con el identificador " + idUsuario + '.'));
    }

    /** @return todos los usuarios registrados */
    public List<Usuario> listar() {
        return usuarioRepositorio.listar();
    }

    /**
     * Valida las credenciales de la historia H-02.
     *
     * @param correo    correo escrito
     * @param contrasena clave escrita
     * @return el usuario cuando las credenciales son correctas
     * @throws IllegalStateException cuando el correo no existe, la clave no coincide o la cuenta esta inactiva
     */
    public Usuario autenticar(String correo, String contrasena) {
        if (correo == null || correo.isBlank() || contrasena == null || contrasena.isBlank()) {
            throw new IllegalStateException("Debe escribir el correo y la contrasena.");
        }

        Usuario usuario = usuarioRepositorio.buscarPorCorreo(correo.trim().toLowerCase())
                .orElseThrow(() -> new IllegalStateException("El correo o la contrasena no son correctos."));

        if (!ClaveUtil.coinciden(contrasena, usuario.getContrasena())) {
            throw new IllegalStateException("El correo o la contrasena no son correctos.");
        }
        if (!usuario.isActivo()) {
            throw new IllegalStateException("La cuenta esta bloqueada. Contacte al administrador.");
        }
        return usuario;
    }

    // ------------------------------------------------------------------
    // Validaciones por campo
    // ------------------------------------------------------------------

    private void validarNombre(Validacion validacion, String valor, String campo, String etiqueta) {
        if (valor == null || valor.isBlank()) {
            validacion.agregar(campo, etiqueta + " es obligatorio.");
            return;
        }
        if (valor.length() < 2) {
            validacion.agregar(campo, etiqueta + " debe tener al menos 2 caracteres.");
            return;
        }
        if (valor.length() > 50) {
            validacion.agregar(campo, etiqueta + " admite maximo 50 caracteres.");
            return;
        }
        if (!NOMBRE_VALIDO.matcher(valor).matches()) {
            validacion.agregar(campo, etiqueta + " solo admite letras, espacios, punto, apostrofo y guion.");
        }
    }

    private void validarCorreo(Validacion validacion, String correo, int idExcluir) {
        if (correo == null || correo.isBlank()) {
            validacion.agregar("correo", "El correo es obligatorio.");
            return;
        }
        if (correo.length() > 100) {
            validacion.agregar("correo", "El correo admite maximo 100 caracteres.");
            return;
        }
        if (!CORREO_VALIDO.matcher(correo).matches()) {
            validacion.agregar("correo", "Escriba un correo valido, por ejemplo nombre@dominio.com.");
            return;
        }
        if (usuarioRepositorio.existeCorreo(correo, idExcluir)) {
            validacion.agregar("correo", "Ese correo ya esta registrado.");
        }
    }

    private void validarClave(Validacion validacion, String contrasena, String confirmacion) {
        if (contrasena == null || contrasena.isBlank()) {
            validacion.agregar("contrasena", "La contrasena es obligatoria.");
            return;
        }
        if (contrasena.length() < CLAVE_MINIMA) {
            validacion.agregar("contrasena", "La contrasena debe tener al menos " + CLAVE_MINIMA + " caracteres.");
            return;
        }
        if (contrasena.length() > CLAVE_MAXIMA) {
            validacion.agregar("contrasena", "La contrasena admite maximo " + CLAVE_MAXIMA + " caracteres.");
            return;
        }
        boolean tieneLetra = contrasena.chars().anyMatch(Character::isLetter);
        boolean tieneNumero = contrasena.chars().anyMatch(Character::isDigit);
        if (!tieneLetra || !tieneNumero) {
            validacion.agregar("contrasena", "La contrasena debe combinar letras y numeros.");
            return;
        }
        if (confirmacion == null || !contrasena.equals(confirmacion)) {
            validacion.agregar("confirmacion", "La confirmacion no coincide con la contrasena.");
        }
    }

    private void validarFoto(Validacion validacion, String foto) {
        if (foto == null || foto.isBlank()) {
            return;
        }
        if (foto.length() > 255) {
            validacion.agregar("fotoPerfil", "La direccion de la foto admite maximo 255 caracteres.");
            return;
        }
        if (!URL_VALIDA.matcher(foto).matches()) {
            validacion.agregar("fotoPerfil", "La foto debe ser una direccion que empiece por http:// o https://.");
        }
    }

    private void validarEstado(Validacion validacion, String estado) {
        if (estado == null || estado.isBlank()) {
            validacion.agregar("estado", "Seleccione el estado de la cuenta.");
            return;
        }
        if (!"Activo".equals(estado) && !"Inactivo".equals(estado)) {
            validacion.agregar("estado", "El estado debe ser Activo o Inactivo.");
        }
    }
}
