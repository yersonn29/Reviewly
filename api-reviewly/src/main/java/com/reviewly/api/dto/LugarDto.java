package com.reviewly.api.dto;

import com.reviewly.api.modelo.Lugar;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada y salida del recurso lugar.
 */
public final class LugarDto {

    private LugarDto() {
        // Contenedor de records: no se instancia.
    }

    /** Datos para crear o actualizar un lugar. */
    public record Entrada(
            @NotBlank(message = "El nombre del lugar es obligatorio")
            @Size(max = 100, message = "El nombre admite maximo 100 caracteres")
            String nombre,

            @NotBlank(message = "La direccion es obligatoria")
            @Size(max = 150, message = "La direccion admite maximo 150 caracteres")
            String direccion,

            @NotBlank(message = "La ciudad es obligatoria")
            @Size(max = 60, message = "La ciudad admite maximo 60 caracteres")
            String ciudad,

            String descripcion,

            @Size(max = 255, message = "La imagen admite maximo 255 caracteres")
            String imagen,

            @NotNull(message = "La categoria es obligatoria")
            Integer idCategoria
    ) {
    }

    /** Datos que devuelve la API, con el nombre de la categoria resuelto. */
    public record Salida(
            Integer idLugar,
            String nombre,
            String direccion,
            String ciudad,
            String descripcion,
            String imagen,
            Integer idCategoria,
            String categoria
    ) {

        /** Convierte la entidad en el objeto de respuesta. */
        public static Salida desde(Lugar lugar) {
            return new Salida(
                    lugar.getIdLugar(),
                    lugar.getNombre(),
                    lugar.getDireccion(),
                    lugar.getCiudad(),
                    lugar.getDescripcion(),
                    lugar.getImagen(),
                    lugar.getCategoria().getIdCategoria(),
                    lugar.getCategoria().getNombre());
        }
    }
}
