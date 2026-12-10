package com.reviewly.api.repositorio;

import com.reviewly.api.modelo.Lugar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acceso a los datos de la tabla lugar.
 */
public interface LugarRepositorio extends JpaRepository<Lugar, Integer> {

    /** Lista los lugares de una categoria. */
    List<Lugar> findByCategoriaIdCategoria(Integer idCategoria);

    /** Busca lugares cuyo nombre o ciudad contengan el texto indicado. */
    List<Lugar> findByNombreContainingIgnoreCaseOrCiudadContainingIgnoreCase(String nombre, String ciudad);

    /** Verifica si una categoria tiene lugares asociados. */
    boolean existsByCategoriaIdCategoria(Integer idCategoria);
}
