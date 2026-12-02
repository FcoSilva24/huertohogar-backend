package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.modelo.Rol;
import jakarta.validation.constraints.NotNull;

public record CambiarRolRequest(@NotNull(message = "Indica el rol nuevo.") Rol rol) {
}
