package com.reviewly.api.repositorio;

import com.reviewly.api.modelo.Resena;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acceso a los datos de la tabla resena.
 */
public interface ResenaRepositorio extends JpaRepository<Resena, Integer> {

    /** Resenas publicadas sobre un producto (H-06). */
    List<Resena> findByProductoIdProducto(Integer idProducto);

    /** Resenas publicadas sobre un lugar (H-06). */
    List<Resena> findByLugarIdLugar(Integer idLugar);

    /** Resenas escritas por un usuario. */
    List<Resena> findByUsuarioIdUsuario(Integer idUsuario);

    /** Cuenta las resenas de un usuario antes de eliminarlo. */
    long countByUsuarioIdUsuario(Integer idUsuario);
}
