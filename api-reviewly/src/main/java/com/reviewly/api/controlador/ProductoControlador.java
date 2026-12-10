package com.reviewly.api.controlador;

import com.reviewly.api.dto.ProductoDto;
import com.reviewly.api.servicio.ProductoServicio;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Servicios REST del recurso producto.
 *
 * GET    /api/productos?texto=&categoriaId=   busqueda y filtro (H-03)
 * GET    /api/productos/{id}
 * POST   /api/productos
 * PUT    /api/productos/{id}
 * DELETE /api/productos/{id}
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoControlador {

    private final ProductoServicio productoServicio;

    public ProductoControlador(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    /**
     * Lista los productos.
     *
     * @param texto       palabra clave del nombre (opcional)
     * @param categoriaId identificador de la categoria (opcional)
     */
    @GetMapping
    public List<ProductoDto.Salida> listar(@RequestParam(required = false) String texto,
                                           @RequestParam(required = false) Integer categoriaId) {
        return productoServicio.listar(texto, categoriaId);
    }

    /** Devuelve un producto por su identificador. */
    @GetMapping("/{id}")
    public ProductoDto.Salida consultar(@PathVariable Integer id) {
        return productoServicio.consultar(id);
    }

    /** Crea un producto nuevo. */
    @PostMapping
    public ResponseEntity<ProductoDto.Salida> crear(@Valid @RequestBody ProductoDto.Entrada entrada) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoServicio.crear(entrada));
    }

    /** Actualiza un producto existente. */
    @PutMapping("/{id}")
    public ProductoDto.Salida actualizar(@PathVariable Integer id, @Valid @RequestBody ProductoDto.Entrada entrada) {
        return productoServicio.actualizar(id, entrada);
    }

    /** Elimina un producto. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productoServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
