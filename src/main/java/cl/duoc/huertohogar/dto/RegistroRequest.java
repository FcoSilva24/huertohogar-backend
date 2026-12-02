package cl.duoc.huertohogar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Mismas reglas que el frontend: la API tambien se puede llamar sin la pagina.
public record RegistroRequest(
        @NotBlank(message = "Ingresa tu nombre.")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres.")
        String nombres,

        @NotBlank(message = "Ingresa tus apellidos.")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres.")
        String apellidos,

        @NotBlank(message = "Ingresa tu correo.")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres.")
        @Pattern(
                regexp = "^[^@\\s]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Solo aceptamos correos @duoc.cl, @profesor.duoc.cl y @gmail.com.")
        String correo,

        @NotBlank(message = "Ingresa una contrasena.")
        @Size(min = 4, max = 10, message = "La contrasena debe tener entre 4 y 10 caracteres.")
        String contrasena) {
}
