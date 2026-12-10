package com.reviewly.api.dto;

import com.reviewly.api.modelo.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Datos de entrada y salida del recurso usuario.
 *
 * La clase contenedora evita crear dos archivos por cada entidad y mantiene
 * juntas las dos caras del mismo recurso.
 */
public final class UsuarioDto {

    private UsuarioDto() {
        // Contenedor de records: no se instancia.
    }

    /**
     * Datos que envia el cliente para registrar o actualizar un usuario.
     *
     * La contrasena es opcional al actualizar: si llega vacia se conserva la
     * que ya esta almacenada.
     */
    public record Entrada(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 50, message = "El nombre admite maximo 50 caracteres")
            String nombre,

            @NotBlank(message = "El apellido es obligatorio")
            @Size(max = 50, message = "El apellido admite maximo 50 caracteres")
            String apellido,

            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no tiene un formato valido")
            @Size(max = 100, message = "El correo admite maximo 100 caracteres")
            String correo,

            @Size(min = 8, max = 100, message = "La contrasena debe tener entre 8 y 100 caracteres")
            String contrasena,

            @Size(max = 255, message = "La foto de perfil admite maximo 255 caracteres")
            String fotoPerfil,

            @Pattern(regexp = "Activo|Inactivo", message = "El estado solo admite Activo o Inactivo")
            String estado
    ) {
    }

    /** Datos que devuelve la API. Nunca incluye la contrasena. */
    public record Salida(
            Integer idUsuario,
            String nombre,
            String apellido,
            String correo,
            String fotoPerfil,
            LocalDateTime fechaRegistro,
            String estado
    ) {

        /** Convierte la entidad en el objeto de respuesta. */
        public static Salida desde(Usuario usuario) {
            return new Salida(
                    usuario.getIdUsuario(),
                    usuario.getNombre(),
                    usuario.getApellido(),
                    usuario.getCorreo(),
                    usuario.getFotoPerfil(),
                    usuario.getFechaRegistro(),
                    usuario.getEstado());
        }
    }
}
