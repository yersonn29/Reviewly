package com.reviewly.api.servicio;

import com.reviewly.api.dto.ResenaDto;
import com.reviewly.api.excepcion.RecursoNoEncontradoException;
import com.reviewly.api.excepcion.ReglaNegocioException;
import com.reviewly.api.modelo.Resena;
import com.reviewly.api.repositorio.LugarRepositorio;
import com.reviewly.api.repositorio.ProductoRepositorio;
import com.reviewly.api.repositorio.ResenaRepositorio;
import com.reviewly.api.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Reglas de negocio del recurso resena.
 *
 * Atiende la publicacion (H-04), la consulta con filtros (H-06) y la
 * moderacion de contenido (H-07).
 */
@Service
public class ResenaServicio {

    private final ResenaRepositorio resenaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final LugarRepositorio lugarRepositorio;

    public ResenaServicio(ResenaRepositorio resenaRepositorio,
                          UsuarioRepositorio usuarioRepositorio,
                          ProductoRepositorio productoRepositorio,
                          LugarRepositorio lugarRepositorio) {
        this.resenaRepositorio = resenaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.lugarRepositorio = lugarRepositorio;
    }

    /**
     * Lista las resenas aplicando los filtros disponibles.
     *
     * @param idProducto filtra por producto (opcional)
     * @param idLugar    filtra por lugar (opcional)
     * @param idUsuario  filtra por autor (opcional)
     * @param orden      "recientes" (por defecto) o "antiguas"
     */
    @Transactional(readOnly = true)
    public List<ResenaDto.Salida> listar(Integer idProducto, Integer idLugar, Integer idUsuario, String orden) {
        List<Resena> resenas;
        if (idProducto != null) {
            resenas = new ArrayList<>(resenaRepositorio.findByProductoIdProducto(idProducto));
        } else if (idLugar != null) {
            resenas = new ArrayList<>(resenaRepositorio.findByLugarIdLugar(idLugar));
        } else if (idUsuario != null) {
            resenas = new ArrayList<>(resenaRepositorio.findByUsuarioIdUsuario(idUsuario));
        } else {
            resenas = new ArrayList<>(resenaRepositorio.findAll());
        }

        Comparator<Resena> porFecha = Comparator.comparing(Resena::getFechaPublicacion);
        resenas.sort("antiguas".equalsIgnoreCase(orden) ? porFecha : porFecha.reversed());
        return resenas.stream().map(ResenaDto.Salida::desde).toList();
    }

    /** Busca una resena por su identificador. */
    @Transactional(readOnly = true)
    public ResenaDto.Salida consultar(Integer id) {
        return ResenaDto.Salida.desde(obtener(id));
    }

    /** Publica una resena nueva (H-04). */
    @Transactional
    public ResenaDto.Salida crear(ResenaDto.Entrada entrada) {
        validarDestino(entrada.idProducto(), entrada.idLugar());
        Resena resena = new Resena();
        aplicarDatos(resena, entrada);
        resena.setFechaPublicacion(LocalDateTime.now());
        return ResenaDto.Salida.desde(resenaRepositorio.save(resena));
    }

    /** Edita una resena existente. */
    @Transactional
    public ResenaDto.Salida actualizar(Integer id, ResenaDto.Entrada entrada) {
        validarDestino(entrada.idProducto(), entrada.idLugar());
        Resena resena = obtener(id);
        aplicarDatos(resena, entrada);
        return ResenaDto.Salida.desde(resenaRepositorio.save(resena));
    }

    /** Elimina una resena (moderacion de contenido, H-07). */
    @Transactional
    public void eliminar(Integer id) {
        resenaRepositorio.delete(obtener(id));
    }

    /**
     * Una resena se asocia a un producto o a un lugar, nunca a los dos.
     * Es la misma regla que aplica la restriccion chk_resena_destino.
     */
    private void validarDestino(Integer idProducto, Integer idLugar) {
        boolean tieneProducto = idProducto != null;
        boolean tieneLugar = idLugar != null;
        if (tieneProducto == tieneLugar) {
            throw new ReglaNegocioException(
                    "La resena debe asociarse a un producto o a un lugar, pero no a los dos.");
        }
    }

    /** Copia los datos de entrada a la entidad y resuelve las relaciones. */
    private void aplicarDatos(Resena resena, ResenaDto.Entrada entrada) {
        resena.setTitulo(entrada.titulo().trim());
        resena.setComentario(entrada.comentario().trim());
        resena.setUsuario(usuarioRepositorio.findById(entrada.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con id " + entrada.idUsuario() + ".")));

        if (entrada.idProducto() != null) {
            resena.setProducto(productoRepositorio.findById(entrada.idProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe el producto con id " + entrada.idProducto() + ".")));
            resena.setLugar(null);
        } else {
            resena.setLugar(lugarRepositorio.findById(entrada.idLugar())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe el lugar con id " + entrada.idLugar() + ".")));
            resena.setProducto(null);
        }
    }

    /** Recupera la entidad o lanza el error 404 correspondiente. */
    private Resena obtener(Integer id) {
        return resenaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la resena con id " + id + "."));
    }
}
