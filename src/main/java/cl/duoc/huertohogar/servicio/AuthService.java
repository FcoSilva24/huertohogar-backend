package cl.duoc.huertohogar.servicio;

import cl.duoc.huertohogar.dto.AuthResponse;
import cl.duoc.huertohogar.dto.LoginRequest;
import cl.duoc.huertohogar.dto.RegistroRequest;
import cl.duoc.huertohogar.dto.UsuarioDto;
import cl.duoc.huertohogar.excepcion.CredencialesInvalidasException;
import cl.duoc.huertohogar.excepcion.RecursoNoEncontradoException;
import cl.duoc.huertohogar.excepcion.ReglaNegocioException;
import cl.duoc.huertohogar.modelo.Rol;
import cl.duoc.huertohogar.modelo.Usuario;
import cl.duoc.huertohogar.repositorio.UsuarioRepository;
import cl.duoc.huertohogar.seguridad.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    private static final String MENSAJE_LOGIN_INVALIDO =
            "Ese correo y contrasena no coinciden con ninguna cuenta registrada.";
    private static final String MENSAJE_SESION_EXPIRADA =
            "Tu sesion expiro. Inicia sesion de nuevo.";

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Desde el registro publico siempre nace como CLIENTE.
    public UsuarioDto registrar(RegistroRequest datos) {
        String correo = datos.correo().trim().toLowerCase();

        if (usuarios.existsByCorreoIgnoreCase(correo)) {
            throw new ReglaNegocioException("Ya existe una cuenta registrada con ese correo.");
        }

        Usuario nuevo = new Usuario(
                datos.nombres().trim(),
                datos.apellidos().trim(),
                correo,
                passwordEncoder.encode(datos.contrasena()),
                Rol.CLIENTE);

        return UsuarioDto.desde(usuarios.save(nuevo));
    }

    // Mismo mensaje si falla el correo o la clave: no revela que correos existen.
    public AuthResponse iniciarSesion(LoginRequest datos) {
        Usuario usuario = usuarios.findByCorreoIgnoreCase(datos.correo().trim())
                .filter(u -> passwordEncoder.matches(datos.contrasena(), u.getContrasena()))
                .orElseThrow(() -> new CredencialesInvalidasException(MENSAJE_LOGIN_INVALIDO));

        return emitirTokens(usuario);
    }

    // Cambia un refresh token valido por tokens nuevos.
    public AuthResponse renovar(String refreshToken) {
        Claims claims;
        try {
            claims = jwtService.validar(refreshToken, JwtService.TIPO_REFRESCO);
        } catch (JwtException | IllegalArgumentException e) {
            throw new CredencialesInvalidasException(MENSAJE_SESION_EXPIRADA);
        }

        Usuario usuario = usuarios.findByCorreoIgnoreCase(claims.getSubject())
                .filter(u -> jwtService.versionVigente(claims, u))
                .orElseThrow(() -> new CredencialesInvalidasException(MENSAJE_SESION_EXPIRADA));

        return emitirTokens(usuario);
    }

    // Anula todos los tokens del usuario.
    public void cerrarSesion(String correo) {
        buscar(correo).invalidarTokens();
        // Sin save(): JPA guarda el cambio al terminar la transaccion.
    }

    @Transactional(readOnly = true)
    public UsuarioDto usuarioActual(String correo) {
        return UsuarioDto.desde(buscar(correo));
    }

    private Usuario buscar(String correo) {
        return usuarios.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + correo + "."));
    }

    private AuthResponse emitirTokens(Usuario usuario) {
        return new AuthResponse(
                jwtService.generarTokenAcceso(usuario),
                jwtService.generarTokenRefresco(usuario),
                "Bearer",
                jwtService.getExpiracionAccesoSegundos(),
                UsuarioDto.desde(usuario));
    }
}
