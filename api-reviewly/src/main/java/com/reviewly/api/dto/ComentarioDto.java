package com.reviewly.api.dto;

import com.reviewly.api.modelo.Comentario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Datos de entrada y salida del recurso comentario.
 */
public final class ComentarioDto {

    private ComentarioDto() {
        // Contenedor de records: no se instancia.
    }

    /** Datos para comentar una resena existente. */
    public record Entrada(
            @NotBlank(message = "El contenido del comentario es obligatorio")
            @Size(max = 1000, message = "El comentario admite maximo 1000 caracteres")
            String contenido,

            @NotNull(message = "El usuario es obligatorio")
            Integer idUsuario,

            @NotNull(message = "La resena es obligatoria")
            Integer idResena
    ) {
    }

    /** Datos para editar el contenido de un comentario. */
    public record CambioContenido(
            @NotBlank(message = "El contenido del comentario es obligatorio")
            @Size(max = 1000, message = "El comentario admite maximo 1000 caracteres")
            String contenido
    ) {
    }

    /** Datos que devuelve la API. */
    public record Salida(
            Integer idComentario,
            String contenido,
            LocalDateTime fechaPublicacion,
            Integer idUsuario,
            String usuario,
            Integer idResena
    ) {

        /** Convierte la entidad en el objeto de respuesta. */
        public static Salida desde(Comentario comentario) {
            return new Salida(
                    comentario.getIdComentario(),
                    comentario.getContenido(),
                    comentario.getFechaPublicacion(),
                    comentario.getUsuario().getIdUsuario(),
                    comentario.getUsuario().getNombre() + " " + comentario.getUsuario().getApellido(),
                    comentario.getResena().getIdResena());
        }
    }
}
