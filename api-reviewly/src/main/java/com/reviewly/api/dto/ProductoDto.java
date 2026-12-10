package com.reviewly.api.dto;

import com.reviewly.api.modelo.Producto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Datos de entrada y salida del recurso producto.
 */
public final class ProductoDto {

    private ProductoDto() {
        // Contenedor de records: no se instancia.
    }

    /** Datos para crear o actualizar un producto. */
    public record Entrada(
            @NotBlank(message = "El nombre del producto es obligatorio")
            @Size(max = 100, message = "El nombre admite maximo 100 caracteres")
            String nombre,

            @NotNull(message = "El precio es obligatorio")
            @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
            BigDecimal precio,

            @Size(max = 60, message = "La marca admite maximo 60 caracteres")
            String marca,

            @Size(max = 255, message = "La imagen admite maximo 255 caracteres")
            String imagen,

            @NotNull(message = "La categoria es obligatoria")
            Integer idCategoria
    ) {
    }

    /** Datos que devuelve la API, con el nombre de la categoria resuelto. */
    public record Salida(
            Integer idProducto,
            String nombre,
            BigDecimal precio,
            String marca,
            String imagen,
            LocalDateTime fechaRegistro,
            Integer idCategoria,
            String categoria
    ) {

        /** Convierte la entidad en el objeto de respuesta. */
        public static Salida desde(Producto producto) {
            return new Salida(
                    producto.getIdProducto(),
                    producto.getNombre(),
                    producto.getPrecio(),
                    producto.getMarca(),
                    producto.getImagen(),
                    producto.getFechaRegistro(),
                    producto.getCategoria().getIdCategoria(),
                    producto.getCategoria().getNombre());
        }
    }
}
