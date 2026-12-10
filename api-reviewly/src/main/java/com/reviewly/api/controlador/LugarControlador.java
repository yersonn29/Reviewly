package com.reviewly.api.controlador;

import com.reviewly.api.dto.LugarDto;
import com.reviewly.api.servicio.LugarServicio;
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
 * Servicios REST del recurso lugar.
 *
 * GET    /api/lugares?texto=&categoriaId=
 * GET    /api/lugares/{id}
 * POST   /api/lugares
 * PUT    /api/lugares/{id}
 * DELETE /api/lugares/{id}
 */
@RestController
@RequestMapping("/api/lugares")
public class LugarControlador {

    private final LugarServicio lugarServicio;

    public LugarControlador(LugarServicio lugarServicio) {
        this.lugarServicio = lugarServicio;
    }

    /**
     * Lista los lugares.
     *
     * @param texto       palabra clave del nombre o de la ciudad (opcional)
     * @param categoriaId identificador de la categoria (opcional)
     */
    @GetMapping
    public List<LugarDto.Salida> listar(@RequestParam(required = false) String texto,
                                        @RequestParam(required = false) Integer categoriaId) {
        return lugarServicio.listar(texto, categoriaId);
    }

    /** Devuelve un lugar por su identificador. */
    @GetMapping("/{id}")
    public LugarDto.Salida consultar(@PathVariable Integer id) {
        return lugarServicio.consultar(id);
    }

    /** Crea un lugar nuevo. */
    @PostMapping
    public ResponseEntity<LugarDto.Salida> crear(@Valid @RequestBody LugarDto.Entrada entrada) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lugarServicio.crear(entrada));
    }

    /** Actualiza un lugar existente. */
    @PutMapping("/{id}")
    public LugarDto.Salida actualizar(@PathVariable Integer id, @Valid @RequestBody LugarDto.Entrada entrada) {
        return lugarServicio.actualizar(id, entrada);
    }

    /** Elimina un lugar. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        lugarServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
