package cl.duoc.huertohogar.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(@NotBlank(message = "Falta el token de renovacion.") String refreshToken) {
}
