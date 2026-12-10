package com.reviewly.api.servicio;

import com.reviewly.api.dto.ProductoDto;
import com.reviewly.api.excepcion.RecursoNoEncontradoException;
import com.reviewly.api.modelo.Categoria;
import com.reviewly.api.modelo.Producto;
import com.reviewly.api.repositorio.CategoriaRepositorio;
import com.reviewly.api.repositorio.ProductoRepositorio;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Reglas de negocio del recurso producto.
 *
 * Implementa la busqueda por palabra clave y el filtro por categoria que pide
 * la historia de usuario H-03.
 */
@Service
public class ProductoServicio {

    private final ProductoRepositorio productoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;

    public ProductoServicio(ProductoRepositorio productoRepositorio, CategoriaRepositorio categoriaRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
    }

    /**
     * Lista los productos y permite filtrar por texto y por categoria.
     *
     * @param texto       parte del nombre del producto (opcional)
     * @param idCategoria categoria a la que debe pertenecer (opcional)
     */
    @Transactional(readOnly = true)
    public List<ProductoDto.Salida> listar(String texto, Integer idCategoria) {
        List<Producto> productos;
        if (texto != null && !texto.isBlank() && idCategoria != null) {
            productos = productoRepositorio.findByNombreContainingIgnoreCaseAndCategoriaIdCategoria(texto.trim(), idCategoria);
        } else if (idCategoria != null) {
            productos = productoRepositorio.findByCategoriaIdCategoria(idCategoria);
        } else if (texto != null && !texto.isBlank()) {
            productos = productoRepositorio.findByNombreContainingIgnoreCase(texto.trim());
        } else {
            productos = productoRepositorio.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        }
        return productos.stream().map(ProductoDto.Salida::desde).toList();
    }

    /** Busca un producto por su identificador. */
    @Transactional(readOnly = true)
    public ProductoDto.Salida consultar(Integer id) {
        return ProductoDto.Salida.desde(obtener(id));
    }

    /** Crea un producto asociado a una categoria existente. */
    @Transactional
    public ProductoDto.Salida crear(ProductoDto.Entrada entrada) {
        Producto producto = new Producto();
        producto.setNombre(entrada.nombre().trim());
        producto.setPrecio(entrada.precio());
        producto.setMarca(entrada.marca());
        producto.setImagen(entrada.imagen());
        producto.setFechaRegistro(LocalDateTime.now());
        producto.setCategoria(obtenerCategoria(entrada.idCategoria()));
        return ProductoDto.Salida.desde(productoRepositorio.save(producto));
    }

    /** Actualiza los datos de un producto. */
    @Transactional
    public ProductoDto.Salida actualizar(Integer id, ProductoDto.Entrada entrada) {
        Producto producto = obtener(id);
        producto.setNombre(entrada.nombre().trim());
        producto.setPrecio(entrada.precio());
        producto.setMarca(entrada.marca());
        producto.setImagen(entrada.imagen());
        producto.setCategoria(obtenerCategoria(entrada.idCategoria()));
        return ProductoDto.Salida.desde(productoRepositorio.save(producto));
    }

    /** Elimina un producto. */
    @Transactional
    public void eliminar(Integer id) {
        productoRepositorio.delete(obtener(id));
    }

    /** Recupera la entidad o lanza el error 404 correspondiente. */
    private Producto obtener(Integer id) {
        return productoRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id + "."));
    }

    /** Valida que la categoria indicada exista. */
    private Categoria obtenerCategoria(Integer idCategoria) {
        return categoriaRepositorio.findById(idCategoria)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la categoria con id " + idCategoria + "."));
    }
}
