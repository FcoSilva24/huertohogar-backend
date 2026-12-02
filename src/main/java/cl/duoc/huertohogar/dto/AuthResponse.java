package cl.duoc.huertohogar.dto;

// accessToken dura 15 min; refreshToken dura 7 dias y solo sirve para renovarlo.
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tipo,
        long expiraEnSegundos,
        UsuarioDto usuario) {
}
