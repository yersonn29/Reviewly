package com.reviewly.api.servicio;

import com.reviewly.api.dto.LugarDto;
import com.reviewly.api.excepcion.RecursoNoEncontradoException;
import com.reviewly.api.modelo.Categoria;
import com.reviewly.api.modelo.Lugar;
import com.reviewly.api.repositorio.CategoriaRepositorio;
import com.reviewly.api.repositorio.LugarRepositorio;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Reglas de negocio del recurso lugar.
 *
 * Los lugares son sitios (restaurantes, tiendas) que tambien reciben resenas
 * y calificaciones, igual que los productos.
 */
@Service
public class LugarServicio {

    private final LugarRepositorio lugarRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;

    public LugarServicio(LugarRepositorio lugarRepositorio, CategoriaRepositorio categoriaRepositorio) {
        this.lugarRepositorio = lugarRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
    }

    /**
     * Lista los lugares y permite filtrar por texto o por categoria.
     *
     * @param texto       parte del nombre o de la ciudad (opcional)
     * @param idCategoria categoria a la que debe pertenecer (opcional)
     */
    @Transactional(readOnly = true)
    public List<LugarDto.Salida> listar(String texto, Integer idCategoria) {
        List<Lugar> lugares;
        if (idCategoria != null) {
            lugares = lugarRepositorio.findByCategoriaIdCategoria(idCategoria);
        } else if (texto != null && !texto.isBlank()) {
            lugares = lugarRepositorio.findByNombreContainingIgnoreCaseOrCiudadContainingIgnoreCase(texto.trim(), texto.trim());
        } else {
            lugares = lugarRepositorio.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        }
        return lugares.stream().map(LugarDto.Salida::desde).toList();
    }

    /** Busca un lugar por su identificador. */
    @Transactional(readOnly = true)
    public LugarDto.Salida consultar(Integer id) {
        return LugarDto.Salida.desde(obtener(id));
    }

    /** Crea un lugar asociado a una categoria existente. */
    @Transactional
    public LugarDto.Salida crear(LugarDto.Entrada entrada) {
        Lugar lugar = new Lugar();
        lugar.setNombre(entrada.nombre().trim());
        lugar.setDireccion(entrada.direccion().trim());
        lugar.setCiudad(entrada.ciudad().trim());
        lugar.setDescripcion(entrada.descripcion());
        lugar.setImagen(entrada.imagen());
        lugar.setCategoria(obtenerCategoria(entrada.idCategoria()));
        return LugarDto.Salida.desde(lugarRepositorio.save(lugar));
    }

    /** Actualiza los datos de un lugar. */
    @Transactional
    public LugarDto.Salida actualizar(Integer id, LugarDto.Entrada entrada) {
        Lugar lugar = obtener(id);
        lugar.setNombre(entrada.nombre().trim());
        lugar.setDireccion(entrada.direccion().trim());
        lugar.setCiudad(entrada.ciudad().trim());
        lugar.setDescripcion(entrada.descripcion());
        lugar.setImagen(entrada.imagen());
        lugar.setCategoria(obtenerCategoria(entrada.idCategoria()));
        return LugarDto.Salida.desde(lugarRepositorio.save(lugar));
    }

    /** Elimina un lugar. */
    @Transactional
    public void eliminar(Integer id) {
        lugarRepositorio.delete(obtener(id));
    }

    /** Recupera la entidad o lanza el error 404 correspondiente. */
    private Lugar obtener(Integer id) {
        return lugarRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el lugar con id " + id + "."));
    }

    /** Valida que la categoria indicada exista. */
    private Categoria obtenerCategoria(Integer idCategoria) {
        return categoriaRepositorio.findById(idCategoria)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la categoria con id " + idCategoria + "."));
    }
}
