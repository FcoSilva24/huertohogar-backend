package cl.duoc.huertohogar.dto;

import java.time.LocalDateTime;
import java.util.Map;

// Formato comun de errores: mensaje y, si falla una validacion, los campos.
public record ErrorRespuesta(
        int estado,
        String mensaje,
        Map<String, String> campos,
        LocalDateTime fecha) {
    public static ErrorRespuesta de(int estado, String mensaje) {
        return new ErrorRespuesta(estado, mensaje, Map.of(), LocalDateTime.now());
    }

    public static ErrorRespuesta de(int estado, String mensaje, Map<String, String> campos) {
        return new ErrorRespuesta(estado, mensaje, campos, LocalDateTime.now());
    }
}
