package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.modelo.Rol;
import cl.duoc.huertohogar.modelo.Usuario;

// Nunca incluye la contrasena.
public record UsuarioDto(Long id, String nombres, String apellidos, String correo, Rol rol) {
    public static UsuarioDto desde(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombres(), u.getApellidos(), u.getCorreo(), u.getRol());
    }
}
