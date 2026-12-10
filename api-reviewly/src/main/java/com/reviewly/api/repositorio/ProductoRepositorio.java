package com.reviewly.api.repositorio;

import com.reviewly.api.modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acceso a los datos de la tabla producto.
 */
public interface ProductoRepositorio extends JpaRepository<Producto, Integer> {

    /** Lista los productos de una categoria. */
    List<Producto> findByCategoriaIdCategoria(Integer idCategoria);

    /** Busca productos cuyo nombre contenga el texto indicado. */
    List<Producto> findByNombreContainingIgnoreCase(String texto);

    /** Combina la busqueda por texto con el filtro por categoria (H-03). */
    List<Producto> findByNombreContainingIgnoreCaseAndCategoriaIdCategoria(String texto, Integer idCategoria);

    /** Verifica si una categoria tiene productos asociados. */
    boolean existsByCategoriaIdCategoria(Integer idCategoria);
}
