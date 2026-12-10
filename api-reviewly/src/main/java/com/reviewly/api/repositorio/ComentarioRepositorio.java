package com.reviewly.api.repositorio;

import com.reviewly.api.modelo.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acceso a los datos de la tabla comentario.
 */
public interface ComentarioRepositorio extends JpaRepository<Comentario, Integer> {

    /** Comentarios asociados a una resena. */
    List<Comentario> findByResenaIdResena(Integer idResena);
}
