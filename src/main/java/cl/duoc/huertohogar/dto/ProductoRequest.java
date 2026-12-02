package cl.duoc.huertohogar.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Si falla una validacion, Spring responde 400 antes de llegar al servicio.
public record ProductoRequest(
        @NotBlank(message = "El codigo es obligatorio.")
        @Size(max = 10, message = "El codigo no puede superar los 10 caracteres.")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
        String nombre,

        @NotBlank(message = "La categoria es obligatoria.")
        String categoria,

        @NotNull(message = "El precio es obligatorio.")
        @Min(value = 1, message = "El precio debe ser mayor a 0.")
        Integer precio,

        @NotBlank(message = "El formato es obligatorio.")
        @Size(max = 50, message = "El formato no puede superar los 50 caracteres.")
        String formato,

        @NotNull(message = "El stock es obligatorio.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        Integer stock,

        @Size(max = 255, message = "La ruta de la imagen es demasiado larga.")
        String imagen) {
}
