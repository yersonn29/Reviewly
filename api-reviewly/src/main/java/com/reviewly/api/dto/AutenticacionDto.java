package com.reviewly.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Datos de entrada del inicio de sesion (H-02).
 */
public final class AutenticacionDto {

    private AutenticacionDto() {
        // Contenedor de records: no se instancia.
    }

    /** Credenciales que envia el cliente. */
    public record Entrada(
            @NotBlank(message = "El correo es obligatorio")
            String correo,

            @NotBlank(message = "La contrasena es obligatoria")
            String contrasena
    ) {
    }
}
