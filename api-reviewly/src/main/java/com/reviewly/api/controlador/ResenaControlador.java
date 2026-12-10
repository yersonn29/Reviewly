package com.reviewly.api.controlador;

import com.reviewly.api.dto.ResenaDto;
import com.reviewly.api.servicio.ResenaServicio;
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
 * Servicios REST del recurso resena.
 *
 * GET    /api/resenas?productoId=&lugarId=&usuarioId=&orden=   consulta (H-06)
 * GET    /api/resenas/{id}
 * POST   /api/resenas        publica una resena (H-04)
 * PUT    /api/resenas/{id}
 * DELETE /api/resenas/{id}   modera contenido (H-07)
 */
@RestController
@RequestMapping("/api/resenas")
public class ResenaControlador {

    private final ResenaServicio resenaServicio;

    public ResenaControlador(ResenaServicio resenaServicio) {
        this.resenaServicio = resenaServicio;
    }

    /**
     * Lista las resenas con filtros opcionales.
     *
     * @param productoId identificador del producto
     * @param lugarId    identificador del lugar
     * @param usuarioId  identificador del autor
     * @param orden      "recientes" (por defecto) o "antiguas"
     */
    @GetMapping
    public List<ResenaDto.Salida> listar(@RequestParam(required = false) Integer productoId,
                                         @RequestParam(required = false) Integer lugarId,
                                         @RequestParam(required = false) Integer usuarioId,
                                         @RequestParam(required = false, defaultValue = "recientes") String orden) {
        return resenaServicio.listar(productoId, lugarId, usuarioId, orden);
    }

    /** Devuelve una resena por su identificador. */
    @GetMapping("/{id}")
    public ResenaDto.Salida consultar(@PathVariable Integer id) {
        return resenaServicio.consultar(id);
    }

    /** Publica una resena nueva. */
    @PostMapping
    public ResponseEntity<ResenaDto.Salida> crear(@Valid @RequestBody ResenaDto.Entrada entrada) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resenaServicio.crear(entrada));
    }

    /** Edita una resena existente. */
    @PutMapping("/{id}")
    public ResenaDto.Salida actualizar(@PathVariable Integer id, @Valid @RequestBody ResenaDto.Entrada entrada) {
        return resenaServicio.actualizar(id, entrada);
    }

    /** Elimina una resena. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        resenaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
