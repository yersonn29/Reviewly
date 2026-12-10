package com.reviewly.api.servicio;

import com.reviewly.api.dto.CategoriaDto;
import com.reviewly.api.excepcion.RecursoNoEncontradoException;
import com.reviewly.api.excepcion.ReglaNegocioException;
import com.reviewly.api.modelo.Categoria;
import com.reviewly.api.repositorio.CategoriaRepositorio;
import com.reviewly.api.repositorio.LugarRepositorio;
import com.reviewly.api.repositorio.ProductoRepositorio;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Reglas de negocio del recurso categoria.
 *
 * Las categorias agrupan productos y lugares; por eso una categoria con
 * elementos asociados no se puede eliminar.
 */
@Service
public class CategoriaServicio {

    private final CategoriaRepositorio categoriaRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final LugarRepositorio lugarRepositorio;

    public CategoriaServicio(CategoriaRepositorio categoriaRepositorio,
                             ProductoRepositorio productoRepositorio,
                             LugarRepositorio lugarRepositorio) {
        this.categoriaRepositorio = categoriaRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.lugarRepositorio = lugarRepositorio;
    }

    /** Devuelve todas las categorias ordenadas por nombre. */
    @Transactional(readOnly = true)
    public List<CategoriaDto.Salida> listar() {
        return categoriaRepositorio.findAll(Sort.by(Sort.Direction.ASC, "nombre")).stream()
                .map(CategoriaDto.Salida::desde)
                .toList();
    }

    /** Busca una categoria por su identificador. */
    @Transactional(readOnly = true)
    public CategoriaDto.Salida consultar(Integer id) {
        return CategoriaDto.Salida.desde(obtener(id));
    }

    /** Crea una categoria validando que el nombre no este repetido. */
    @Transactional
    public CategoriaDto.Salida crear(CategoriaDto.Entrada entrada) {
        if (categoriaRepositorio.existsByNombreIgnoreCase(entrada.nombre())) {
            throw new ReglaNegocioException("Ya existe una categoria llamada " + entrada.nombre() + ".");
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(entrada.nombre().trim());
        categoria.setDescripcion(entrada.descripcion());
        return CategoriaDto.Salida.desde(categoriaRepositorio.save(categoria));
    }

    /** Actualiza el nombre y la descripcion de una categoria. */
    @Transactional
    public CategoriaDto.Salida actualizar(Integer id, CategoriaDto.Entrada entrada) {
        Categoria categoria = obtener(id);

        Optional<Categoria> otraConEseNombre = categoriaRepositorio.findByNombreIgnoreCase(entrada.nombre());
        if (otraConEseNombre.isPresent() && !otraConEseNombre.get().getIdCategoria().equals(id)) {
            throw new ReglaNegocioException("El nombre " + entrada.nombre() + " pertenece a otra categoria.");
        }

        categoria.setNombre(entrada.nombre().trim());
        categoria.setDescripcion(entrada.descripcion());
        return CategoriaDto.Salida.desde(categoriaRepositorio.save(categoria));
    }

    /** Elimina una categoria que no tenga productos ni lugares asociados. */
    @Transactional
    public void eliminar(Integer id) {
        Categoria categoria = obtener(id);
        if (productoRepositorio.existsByCategoriaIdCategoria(id) || lugarRepositorio.existsByCategoriaIdCategoria(id)) {
            throw new ReglaNegocioException(
                    "La categoria tiene productos o lugares asociados y no se puede eliminar.");
        }
        categoriaRepositorio.delete(categoria);
    }

    /** Recupera la entidad o lanza el error 404 correspondiente. */
    private Categoria obtener(Integer id) {
        return categoriaRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoria con id " + id + "."));
    }
}
