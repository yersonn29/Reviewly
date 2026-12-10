package com.reviewly.api.repositorio;

import com.reviewly.api.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Acceso a los datos de la tabla categoria.
 */
public interface CategoriaRepositorio extends JpaRepository<Categoria, Integer> {

    /** Busca una categoria por su nombre sin distinguir mayusculas. */
    Optional<Categoria> findByNombreIgnoreCase(String nombre);

    /** Verifica si el nombre de la categoria ya existe. */
    boolean existsByNombreIgnoreCase(String nombre);
}
