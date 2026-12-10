package com.reviewly.api.excepcion;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Estructura unica de las respuestas de error de la API.
 *
 * @param fecha    momento en que se produjo el error
 * @param estado   codigo HTTP devuelto
 * @param mensaje  descripcion general del problema
 * @param detalles lista de incumplimientos puntuales (por ejemplo, campos invalidos)
 */
public record RespuestaError(LocalDateTime fecha, int estado, String mensaje, List<String> detalles) {

    /** Crea una respuesta de error sin detalle adicional. */
    public static RespuestaError de(int estado, String mensaje) {
        return new RespuestaError(LocalDateTime.now(), estado, mensaje, List.of());
    }

    /** Crea una respuesta de error con la lista de incumplimientos detectados. */
    public static RespuestaError de(int estado, String mensaje, List<String> detalles) {
        return new RespuestaError(LocalDateTime.now(), estado, mensaje, detalles);
    }
}
