package com.reviewly.api.servicio;

import com.reviewly.api.dto.CalificacionDto;
import com.reviewly.api.excepcion.RecursoNoEncontradoException;
import com.reviewly.api.excepcion.ReglaNegocioException;
import com.reviewly.api.modelo.Calificacion;
import com.reviewly.api.repositorio.CalificacionRepositorio;
import com.reviewly.api.repositorio.LugarRepositorio;
import com.reviewly.api.repositorio.ProductoRepositorio;
import com.reviewly.api.repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Reglas de negocio del recurso calificacion.
 *
 * Implementa la historia H-05: una calificacion de 1 a 5 estrellas por usuario
 * y por producto (o lugar), con la posibilidad de modificarla.
 */
@Service
public class CalificacionServicio {

    private final CalificacionRepositorio calificacionRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final LugarRepositorio lugarRepositorio;

    public CalificacionServicio(CalificacionRepositorio calificacionRepositorio,
                                UsuarioRepositorio usuarioRepositorio,
                                ProductoRepositorio productoRepositorio,
                                LugarRepositorio lugarRepositorio) {
        this.calificacionRepositorio = calificacionRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.lugarRepositorio = lugarRepositorio;
    }

    /**
     * Lista las calificaciones con los filtros disponibles.
     *
     * @param idProducto filtra por producto (opcional)
     * @param idLugar    filtra por lugar (opcional)
     * @param idUsuario  filtra por usuario (opcional)
     */
    @Transactional(readOnly = true)
    public List<CalificacionDto.Salida> listar(Integer idProducto, Integer idLugar, Integer idUsuario) {
        List<Calificacion> calificaciones;
        if (idProducto != null) {
            calificaciones = calificacionRepositorio.findByProductoIdProducto(idProducto);
        } else if (idLugar != null) {
            calificaciones = calificacionRepositorio.findByLugarIdLugar(idLugar);
        } else if (idUsuario != null) {
            calificaciones = calificacionRepositorio.findByUsuarioIdUsuario(idUsuario);
        } else {
            calificaciones = calificacionRepositorio.findAll();
        }
        return calificaciones.stream().map(CalificacionDto.Salida::desde).toList();
    }

    /** Registra la calificacion de un usuario sobre un producto o lugar. */
    @Transactional
    public CalificacionDto.Salida crear(CalificacionDto.Entrada entrada) {
        validarDestino(entrada.idProducto(), entrada.idLugar());

        boolean yaExiste = entrada.idProducto() != null
                ? calificacionRepositorio.findByUsuarioIdUsuarioAndProductoIdProducto(entrada.idUsuario(), entrada.idProducto()).isPresent()
                : calificacionRepositorio.findByUsuarioIdUsuarioAndLugarIdLugar(entrada.idUsuario(), entrada.idLugar()).isPresent();
        if (yaExiste) {
            throw new ReglaNegocioException(
                    "El usuario ya califico este elemento. Use la actualizacion para cambiar la puntuacion.");
        }

        Calificacion calificacion = new Calificacion();
        calificacion.setPuntuacion(entrada.puntuacion());
        calificacion.setFechaCalificacion(LocalDateTime.now());
        calificacion.setUsuario(usuarioRepositorio.findById(entrada.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con id " + entrada.idUsuario() + ".")));

        if (entrada.idProducto() != null) {
            calificacion.setProducto(productoRepositorio.findById(entrada.idProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe el producto con id " + entrada.idProducto() + ".")));
        } else {
            calificacion.setLugar(lugarRepositorio.findById(entrada.idLugar())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe el lugar con id " + entrada.idLugar() + ".")));
        }
        return CalificacionDto.Salida.desde(calificacionRepositorio.save(calificacion));
    }

    /** Cambia la puntuacion de una calificacion existente. */
    @Transactional
    public CalificacionDto.Salida actualizar(Integer id, Integer puntuacion) {
        if (puntuacion == null || puntuacion < 1 || puntuacion > 5) {
            throw new ReglaNegocioException("La puntuacion debe estar entre 1 y 5 estrellas.");
        }
        Calificacion calificacion = calificacionRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la calificacion con id " + id + "."));
        calificacion.setPuntuacion(puntuacion);
        calificacion.setFechaCalificacion(LocalDateTime.now());
        return CalificacionDto.Salida.desde(calificacionRepositorio.save(calificacion));
    }

    /** Elimina una calificacion. */
    @Transactional
    public void eliminar(Integer id) {
        Calificacion calificacion = calificacionRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la calificacion con id " + id + "."));
        calificacionRepositorio.delete(calificacion);
    }

    /**
     * Calcula el promedio de estrellas de un producto o de un lugar (H-05).
     * Si no hay calificaciones el promedio es 0.
     */
    @Transactional(readOnly = true)
    public CalificacionDto.Promedio promedio(Integer idProducto, Integer idLugar) {
        validarDestino(idProducto, idLugar);
        List<Calificacion> calificaciones = idProducto != null
                ? calificacionRepositorio.findByProductoIdProducto(idProducto)
                : calificacionRepositorio.findByLugarIdLugar(idLugar);

        double promedio = calificaciones.stream()
                .mapToInt(Calificacion::getPuntuacion)
                .average()
                .orElse(0.0);
        double redondeado = Math.round(promedio * 100.0) / 100.0;
        return new CalificacionDto.Promedio(idProducto, idLugar, calificaciones.size(), redondeado);
    }

    /** Una calificacion apunta a un producto o a un lugar, nunca a los dos. */
    private void validarDestino(Integer idProducto, Integer idLugar) {
        boolean tieneProducto = idProducto != null;
        boolean tieneLugar = idLugar != null;
        if (tieneProducto == tieneLugar) {
            throw new ReglaNegocioException(
                    "La calificacion debe asociarse a un producto o a un lugar, pero no a los dos.");
        }
    }
}
