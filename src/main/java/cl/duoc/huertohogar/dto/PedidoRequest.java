package cl.duoc.huertohogar.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PedidoRequest(
        @NotEmpty(message = "El carrito esta vacio.")
        @Valid
        List<LineaPedidoRequest> lineas) {
}
