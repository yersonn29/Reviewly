package com.reviewly.api.controlador;

import com.reviewly.api.dto.UsuarioDto;
import com.reviewly.api.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Servicios REST del recurso usuario.
 *
 * GET    /api/usuarios          lista los usuarios
 * GET    /api/usuarios/{id}     consulta un usuario
 * POST   /api/usuarios          registra un usuario (H-01)
 * PUT    /api/usuarios/{id}     actualiza un usuario
 * PATCH  /api/usuarios/{id}/estado  activa o bloquea la cuenta (H-07)
 * DELETE /api/usuarios/{id}     elimina un usuario sin resenas
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioControlador {

    private final UsuarioServicio usuarioServicio;

    public UsuarioControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    /** Devuelve la lista completa de usuarios. */
    @GetMapping
    public List<UsuarioDto.Salida> listar() {
        return usuarioServicio.listar();
    }

    /** Devuelve un usuario por su identificador. */
    @GetMapping("/{id}")
    public UsuarioDto.Salida consultar(@PathVariable Integer id) {
        return usuarioServicio.consultar(id);
    }

    /** Registra un usuario nuevo y responde con 201 Created. */
    @PostMapping
    public ResponseEntity<UsuarioDto.Salida> crear(@Valid @RequestBody UsuarioDto.Entrada entrada) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioServicio.crear(entrada));
    }

    /** Actualiza los datos de un usuario. */
    @PutMapping("/{id}")
    public UsuarioDto.Salida actualizar(@PathVariable Integer id, @Valid @RequestBody UsuarioDto.Entrada entrada) {
        return usuarioServicio.actualizar(id, entrada);
    }

    /** Activa o bloquea una cuenta enviando estado=Activo o estado=Inactivo. */
    @PatchMapping("/{id}/estado")
    public UsuarioDto.Salida cambiarEstado(@PathVariable Integer id, @RequestParam String estado) {
        return usuarioServicio.cambiarEstado(id, estado);
    }

    /** Elimina un usuario que no tenga resenas publicadas. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        usuarioServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
