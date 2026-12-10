package com.reviewly.api.dto;

import com.reviewly.api.modelo.Calificacion;
import com.reviewly.api.modelo.Lugar;
import com.reviewly.api.modelo.Producto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Datos de entrada y salida del recurso calificacion.
 */
public final class CalificacionDto {

    private CalificacionDto() {
        // Contenedor de records: no se instancia.
    }

    /**
     * Datos para registrar o modificar una calificacion.
     *
     * La puntuacion va de 1 a 5 estrellas (H-05) y debe apuntar a un producto
     * o a un lugar, nunca a los dos.
     */
    public record Entrada(
            @NotNull(message = "La puntuacion es obligatoria")
            @Min(value = 1, message = "La puntuacion minima es 1")
            @Max(value = 5, message = "La puntuacion maxima es 5")
            Integer puntuacion,

            @NotNull(message = "El usuario es obligatorio")
            Integer idUsuario,

            Integer idProducto,

            Integer idLugar
    ) {
    }

    /** Datos que devuelve la API. */
    public record Salida(
            Integer idCalificacion,
            Integer puntuacion,
            LocalDateTime fechaCalificacion,
            Integer idUsuario,
            Integer idProducto,
            Integer idLugar
    ) {

        /** Convierte la entidad en el objeto de respuesta. */
        public static Salida desde(Calificacion calificacion) {
            Producto producto = calificacion.getProducto();
            Lugar lugar = calificacion.getLugar();
            return new Salida(
                    calificacion.getIdCalificacion(),
                    calificacion.getPuntuacion(),
                    calificacion.getFechaCalificacion(),
                    calificacion.getUsuario().getIdUsuario(),
                    producto == null ? null : producto.getIdProducto(),
                    lugar == null ? null : lugar.getIdLugar());
        }
    }

    /** Promedio de calificaciones de un producto o lugar (H-05 y H-06). */
    public record Promedio(Integer idProducto, Integer idLugar, long totalCalificaciones, double promedio) {
    }
}
