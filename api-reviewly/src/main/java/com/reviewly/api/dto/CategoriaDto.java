package com.reviewly.api.dto;

import com.reviewly.api.modelo.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada y salida del recurso categoria.
 */
public final class CategoriaDto {

    private CategoriaDto() {
        // Contenedor de records: no se instancia.
    }

    /** Datos para crear o actualizar una categoria. */
    public record Entrada(
            @NotBlank(message = "El nombre de la categoria es obligatorio")
            @Size(max = 60, message = "El nombre admite maximo 60 caracteres")
            String nombre,

            @Size(max = 255, message = "La descripcion admite maximo 255 caracteres")
            String descripcion
    ) {
    }

    /** Datos que devuelve la API. */
    public record Salida(Integer idCategoria, String nombre, String descripcion) {

        /** Convierte la entidad en el objeto de respuesta. */
        public static Salida desde(Categoria categoria) {
            return new Salida(categoria.getIdCategoria(), categoria.getNombre(), categoria.getDescripcion());
        }
    }
}
