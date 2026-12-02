package cl.duoc.huertohogar.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Solo codigo y cantidad: el precio lo pone el backend desde la base.
public record LineaPedidoRequest(
        @NotBlank(message = "Falta el codigo del producto.") String codigo,
        @NotNull(message = "Falta la cantidad.")
        @Min(value = 1, message = "La cantidad minima es 1.")
        Integer cantidad) {
}
