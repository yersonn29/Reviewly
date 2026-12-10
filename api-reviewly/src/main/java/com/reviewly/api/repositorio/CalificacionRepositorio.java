package com.reviewly.api.repositorio;

import com.reviewly.api.modelo.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a los datos de la tabla calificacion.
 */
public interface CalificacionRepositorio extends JpaRepository<Calificacion, Integer> {

    /** Busca la calificacion de un usuario sobre un producto (una sola por usuario). */
    Optional<Calificacion> findByUsuarioIdUsuarioAndProductoIdProducto(Integer idUsuario, Integer idProducto);

    /** Busca la calificacion de un usuario sobre un lugar (una sola por usuario). */
    Optional<Calificacion> findByUsuarioIdUsuarioAndLugarIdLugar(Integer idUsuario, Integer idLugar);

    /** Calificaciones recibidas por un producto. */
    List<Calificacion> findByProductoIdProducto(Integer idProducto);

    /** Calificaciones recibidas por un lugar. */
    List<Calificacion> findByLugarIdLugar(Integer idLugar);

    /** Calificaciones otorgadas por un usuario. */
    List<Calificacion> findByUsuarioIdUsuario(Integer idUsuario);
}
