package com.reviewly.api.servicio;

import com.reviewly.api.dto.ComentarioDto;
import com.reviewly.api.excepcion.RecursoNoEncontradoException;
import com.reviewly.api.modelo.Comentario;
import com.reviewly.api.repositorio.ComentarioRepositorio;
import com.reviewly.api.repositorio.ResenaRepositorio;
import com.reviewly.api.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Reglas de negocio del recurso comentario.
 *
 * Los comentarios cuelgan de una resena y son la respuesta de otros usuarios
 * a lo que se publico (clase Comentario del diagrama de clases).
 */
@Service
public class ComentarioServicio {

    private final ComentarioRepositorio comentarioRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ResenaRepositorio resenaRepositorio;

    public ComentarioServicio(ComentarioRepositorio comentarioRepositorio,
                              UsuarioRepositorio usuarioRepositorio,
                              ResenaRepositorio resenaRepositorio) {
        this.comentarioRepositorio = comentarioRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.resenaRepositorio = resenaRepositorio;
    }

    /** Lista los comentarios de una resena, del mas reciente al mas antiguo. */
    @Transactional(readOnly = true)
    public List<ComentarioDto.Salida> listarPorResena(Integer idResena) {
        if (!resenaRepositorio.existsById(idResena)) {
            throw new RecursoNoEncontradoException("No existe la resena con id " + idResena + ".");
        }
        return comentarioRepositorio.findByResenaIdResena(idResena).stream()
                .sorted((uno, otro) -> otro.getFechaPublicacion().compareTo(uno.getFechaPublicacion()))
                .map(ComentarioDto.Salida::desde)
                .toList();
    }

    /** Agrega un comentario a una resena existente. */
    @Transactional
    public ComentarioDto.Salida crear(ComentarioDto.Entrada entrada) {
        Comentario comentario = new Comentario();
        comentario.setContenido(entrada.contenido().trim());
        comentario.setFechaPublicacion(LocalDateTime.now());
        comentario.setUsuario(usuarioRepositorio.findById(entrada.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con id " + entrada.idUsuario() + ".")));
        comentario.setResena(resenaRepositorio.findById(entrada.idResena())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la resena con id " + entrada.idResena() + ".")));
        return ComentarioDto.Salida.desde(comentarioRepositorio.save(comentario));
    }

    /** Edita el contenido de un comentario. */
    @Transactional
    public ComentarioDto.Salida actualizar(Integer id, String contenido) {
        Comentario comentario = obtener(id);
        comentario.setContenido(contenido.trim());
        return ComentarioDto.Salida.desde(comentarioRepositorio.save(comentario));
    }

    /** Elimina un comentario. */
    @Transactional
    public void eliminar(Integer id) {
        comentarioRepositorio.delete(obtener(id));
    }

    /** Recupera la entidad o lanza el error 404 correspondiente. */
    private Comentario obtener(Integer id) {
        return comentarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el comentario con id " + id + "."));
    }
}
