package com.reviewly.api.controlador;

import com.reviewly.api.dto.ComentarioDto;
import com.reviewly.api.servicio.ComentarioServicio;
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
 * Servicios REST del recurso comentario.
 *
 * GET    /api/comentarios?resenaId=
 * POST   /api/comentarios
 * PUT    /api/comentarios/{id}
 * DELETE /api/comentarios/{id}
 */
@RestController
@RequestMapping("/api/comentarios")
public class ComentarioControlador {

    private final ComentarioServicio comentarioServicio;

    public ComentarioControlador(ComentarioServicio comentarioServicio) {
        this.comentarioServicio = comentarioServicio;
    }

    /** Lista los comentarios de una resena. */
    @GetMapping
    public List<ComentarioDto.Salida> listar(@RequestParam Integer resenaId) {
        return comentarioServicio.listarPorResena(resenaId);
    }

    /** Agrega un comentario a una resena. */
    @PostMapping
    public ResponseEntity<ComentarioDto.Salida> crear(@Valid @RequestBody ComentarioDto.Entrada entrada) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comentarioServicio.crear(entrada));
    }

    /** Edita el contenido de un comentario. */
    @PutMapping("/{id}")
    public ComentarioDto.Salida actualizar(@PathVariable Integer id,
                                           @Valid @RequestBody ComentarioDto.CambioContenido entrada) {
        return comentarioServicio.actualizar(id, entrada.contenido());
    }

    /** Elimina un comentario. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        comentarioServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
