package com.reviewly.api.dto;

import com.reviewly.api.modelo.Lugar;
import com.reviewly.api.modelo.Producto;
import com.reviewly.api.modelo.Resena;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Datos de entrada y salida del recurso resena.
 */
public final class ResenaDto {

    private ResenaDto() {
        // Contenedor de records: no se instancia.
    }

    /**
     * Datos para publicar o editar una resena.
     *
     * Debe indicarse el producto o el lugar, pero no ambos: la base de datos
     * aplica esa misma regla con la restriccion chk_resena_destino.
     */
    public record Entrada(
            @NotBlank(message = "El titulo es obligatorio")
            @Size(max = 100, message = "El titulo admite maximo 100 caracteres")
            String titulo,

            @NotBlank(message = "El comentario es obligatorio")
            @Size(max = 500, message = "La resena admite maximo 500 caracteres, como pide la historia H-04")
            String comentario,

            @NotNull(message = "El usuario que publica es obligatorio")
            Integer idUsuario,

            Integer idProducto,

            Integer idLugar
    ) {
    }

    /** Datos que devuelve la API, con los nombres de las entidades relacionadas. */
    public record Salida(
            Integer idResena,
            String titulo,
            String comentario,
            LocalDateTime fechaPublicacion,
            Integer idUsuario,
            String usuario,
            Integer idProducto,
            String producto,
            Integer idLugar,
            String lugar
    ) {

        /** Convierte la entidad en el objeto de respuesta. */
        public static Salida desde(Resena resena) {
            Producto producto = resena.getProducto();
            Lugar lugar = resena.getLugar();
            return new Salida(
                    resena.getIdResena(),
                    resena.getTitulo(),
                    resena.getComentario(),
                    resena.getFechaPublicacion(),
                    resena.getUsuario().getIdUsuario(),
                    resena.getUsuario().getNombre() + " " + resena.getUsuario().getApellido(),
                    producto == null ? null : producto.getIdProducto(),
                    producto == null ? null : producto.getNombre(),
                    lugar == null ? null : lugar.getIdLugar(),
                    lugar == null ? null : lugar.getNombre());
        }
    }
}
