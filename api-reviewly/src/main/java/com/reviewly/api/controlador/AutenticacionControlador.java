package com.reviewly.api.controlador;

import com.reviewly.api.dto.AutenticacionDto;
import com.reviewly.api.dto.UsuarioDto;
import com.reviewly.api.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Servicio REST de inicio de sesion (H-02).
 *
 * POST /api/autenticacion/iniciar-sesion
 */
@RestController
@RequestMapping("/api/autenticacion")
public class AutenticacionControlador {

    private final UsuarioServicio usuarioServicio;

    public AutenticacionControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    /**
     * Valida el correo y la contrasena.
     *
     * @return los datos publicos del usuario cuando las credenciales son correctas
     */
    @PostMapping("/iniciar-sesion")
    public UsuarioDto.Salida iniciarSesion(@Valid @RequestBody AutenticacionDto.Entrada entrada) {
        return usuarioServicio.autenticar(entrada.correo(), entrada.contrasena());
    }
}
