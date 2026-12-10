package com.reviewly.api.controlador;

import com.reviewly.api.dto.CategoriaDto;
import com.reviewly.api.servicio.CategoriaServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Servicios REST del recurso categoria.
 *
 * GET    /api/categorias
 * GET    /api/categorias/{id}
 * POST   /api/categorias
 * PUT    /api/categorias/{id}
 * DELETE /api/categorias/{id}
 */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaControlador {

    private final CategoriaServicio categoriaServicio;

    public CategoriaControlador(CategoriaServicio categoriaServicio) {
        this.categoriaServicio = categoriaServicio;
    }

    /** Devuelve la lista de categorias. */
    @GetMapping
    public List<CategoriaDto.Salida> listar() {
        return categoriaServicio.listar();
    }

    /** Devuelve una categoria por su identificador. */
    @GetMapping("/{id}")
    public CategoriaDto.Salida consultar(@PathVariable Integer id) {
        return categoriaServicio.consultar(id);
    }

    /** Crea una categoria nueva. */
    @PostMapping
    public ResponseEntity<CategoriaDto.Salida> crear(@Valid @RequestBody CategoriaDto.Entrada entrada) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaServicio.crear(entrada));
    }

    /** Actualiza una categoria existente. */
    @PutMapping("/{id}")
    public CategoriaDto.Salida actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaDto.Entrada entrada) {
        return categoriaServicio.actualizar(id, entrada);
    }

    /** Elimina una categoria sin productos ni lugares asociados. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        categoriaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
