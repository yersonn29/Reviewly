package com.reviewly.api.controlador;

import com.reviewly.api.dto.CalificacionDto;
import com.reviewly.api.servicio.CalificacionServicio;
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
 * Servicios REST del recurso calificacion (H-05).
 *
 * GET    /api/calificaciones?productoId=&lugarId=&usuarioId=
 * GET    /api/calificaciones/promedio?productoId=   promedio de estrellas
 * POST   /api/calificaciones
 * PUT    /api/calificaciones/{id}?puntuacion=       modifica la puntuacion
 * DELETE /api/calificaciones/{id}
 */
@RestController
@RequestMapping("/api/calificaciones")
public class CalificacionControlador {

    private final CalificacionServicio calificacionServicio;

    public CalificacionControlador(CalificacionServicio calificacionServicio) {
        this.calificacionServicio = calificacionServicio;
    }

    /** Lista las calificaciones con filtros opcionales. */
    @GetMapping
    public List<CalificacionDto.Salida> listar(@RequestParam(required = false) Integer productoId,
                                               @RequestParam(required = false) Integer lugarId,
                                               @RequestParam(required = false) Integer usuarioId) {
        return calificacionServicio.listar(productoId, lugarId, usuarioId);
    }

    /** Calcula el promedio de estrellas de un producto o de un lugar. */
    @GetMapping("/promedio")
    public CalificacionDto.Promedio promedio(@RequestParam(required = false) Integer productoId,
                                             @RequestParam(required = false) Integer lugarId) {
        return calificacionServicio.promedio(productoId, lugarId);
    }

    /** Registra una calificacion nueva. */
    @PostMapping
    public ResponseEntity<CalificacionDto.Salida> crear(@Valid @RequestBody CalificacionDto.Entrada entrada) {
        return ResponseEntity.status(HttpStatus.CREATED).body(calificacionServicio.crear(entrada));
    }

    /** Cambia la puntuacion de una calificacion existente. */
    @PutMapping("/{id}")
    public CalificacionDto.Salida actualizar(@PathVariable Integer id, @RequestParam Integer puntuacion) {
        return calificacionServicio.actualizar(id, puntuacion);
    }

    /** Elimina una calificacion. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        calificacionServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
