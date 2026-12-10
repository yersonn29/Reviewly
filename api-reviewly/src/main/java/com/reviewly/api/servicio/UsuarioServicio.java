package com.reviewly.api.servicio;

import com.reviewly.api.dto.UsuarioDto;
import com.reviewly.api.excepcion.CredencialesInvalidasException;
import com.reviewly.api.excepcion.RecursoNoEncontradoException;
import com.reviewly.api.excepcion.ReglaNegocioException;
import com.reviewly.api.modelo.Usuario;
import com.reviewly.api.repositorio.ResenaRepositorio;
import com.reviewly.api.repositorio.UsuarioRepositorio;
import com.reviewly.api.seguridad.ClaveUtil;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de negocio del recurso usuario.
 *
 * Cubre el registro (H-01), el inicio de sesion (H-02) y la gestion de
 * cuentas que realiza el administrador (H-07).
 */
@Service
public class UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final ResenaRepositorio resenaRepositorio;

    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio, ResenaRepositorio resenaRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.resenaRepositorio = resenaRepositorio;
    }

    /** Devuelve todos los usuarios ordenados por identificador. */
    @Transactional(readOnly = true)
    public List<UsuarioDto.Salida> listar() {
        return usuarioRepositorio.findAll(Sort.by(Sort.Direction.ASC, "idUsuario")).stream()
                .map(UsuarioDto.Salida::desde)
                .toList();
    }

    /** Busca un usuario por su identificador. */
    @Transactional(readOnly = true)
    public UsuarioDto.Salida consultar(Integer id) {
        return UsuarioDto.Salida.desde(obtener(id));
    }

    /** Registra un usuario nuevo validando que el correo no exista (H-01). */
    @Transactional
    public UsuarioDto.Salida crear(UsuarioDto.Entrada entrada) {
        if (entrada.contrasena() == null || entrada.contrasena().isBlank()) {
            throw new ReglaNegocioException("La contrasena es obligatoria al registrar un usuario.");
        }
        if (usuarioRepositorio.existsByCorreoIgnoreCase(entrada.correo())) {
            throw new ReglaNegocioException("El correo " + entrada.correo() + " ya esta registrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(entrada.nombre());
        usuario.setApellido(entrada.apellido());
        usuario.setCorreo(entrada.correo().trim().toLowerCase());
        usuario.setContrasena(ClaveUtil.cifrar(entrada.contrasena()));
        usuario.setFotoPerfil(entrada.fotoPerfil());
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setEstado(entrada.estado() == null ? "Activo" : entrada.estado());
        return UsuarioDto.Salida.desde(usuarioRepositorio.save(usuario));
    }

    /**
     * Actualiza los datos de un usuario.
     * Si la contrasena llega vacia se conserva la almacenada.
     */
    @Transactional
    public UsuarioDto.Salida actualizar(Integer id, UsuarioDto.Entrada entrada) {
        Usuario usuario = obtener(id);

        Optional<Usuario> otroConEseCorreo = usuarioRepositorio.findByCorreoIgnoreCase(entrada.correo());
        if (otroConEseCorreo.isPresent() && !otroConEseCorreo.get().getIdUsuario().equals(id)) {
            throw new ReglaNegocioException("El correo " + entrada.correo() + " pertenece a otro usuario.");
        }

        usuario.setNombre(entrada.nombre());
        usuario.setApellido(entrada.apellido());
        usuario.setCorreo(entrada.correo().trim().toLowerCase());
        usuario.setFotoPerfil(entrada.fotoPerfil());
        if (entrada.estado() != null) {
            usuario.setEstado(entrada.estado());
        }
        if (entrada.contrasena() != null && !entrada.contrasena().isBlank()) {
            usuario.setContrasena(ClaveUtil.cifrar(entrada.contrasena()));
        }
        return UsuarioDto.Salida.desde(usuarioRepositorio.save(usuario));
    }

    /** Activa o bloquea una cuenta, tal como lo pide la historia H-07. */
    @Transactional
    public UsuarioDto.Salida cambiarEstado(Integer id, String estado) {
        if (!"Activo".equalsIgnoreCase(estado) && !"Inactivo".equalsIgnoreCase(estado)) {
            throw new ReglaNegocioException("El estado solo admite los valores Activo o Inactivo.");
        }
        Usuario usuario = obtener(id);
        usuario.setEstado("Activo".equalsIgnoreCase(estado) ? "Activo" : "Inactivo");
        return UsuarioDto.Salida.desde(usuarioRepositorio.save(usuario));
    }

    /**
     * Elimina un usuario.
     * La llave foranea de resena impide borrar cuentas con resenas publicadas.
     */
    @Transactional
    public void eliminar(Integer id) {
        Usuario usuario = obtener(id);
        if (resenaRepositorio.countByUsuarioIdUsuario(id) > 0) {
            throw new ReglaNegocioException(
                    "El usuario tiene resenas publicadas. Debe moderarlas o bloquear la cuenta en lugar de eliminarla.");
        }
        usuarioRepositorio.delete(usuario);
    }

    /**
     * Valida las credenciales de acceso (H-02).
     *
     * @return los datos publicos del usuario autenticado
     */
    @Transactional(readOnly = true)
    public UsuarioDto.Salida autenticar(String correo, String contrasena) {
        if (correo == null || correo.isBlank() || contrasena == null || contrasena.isBlank()) {
            throw new CredencialesInvalidasException("Debe indicar el correo y la contrasena.");
        }
        Usuario usuario = usuarioRepositorio.findByCorreoIgnoreCase(correo.trim())
                .orElseThrow(() -> new CredencialesInvalidasException("El correo no esta registrado."));

        if (!ClaveUtil.cifrar(contrasena).equals(usuario.getContrasena())) {
            throw new CredencialesInvalidasException("La contrasena es incorrecta.");
        }
        if (!"Activo".equalsIgnoreCase(usuario.getEstado())) {
            throw new CredencialesInvalidasException("La cuenta esta inactiva. Contacte al administrador.");
        }
        return UsuarioDto.Salida.desde(usuario);
    }

    /** Recupera la entidad o lanza el error 404 correspondiente. */
    private Usuario obtener(Integer id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id + "."));
    }
}
