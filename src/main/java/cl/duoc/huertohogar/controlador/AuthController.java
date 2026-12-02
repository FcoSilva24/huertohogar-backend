package cl.duoc.huertohogar.controlador;

import cl.duoc.huertohogar.dto.AuthResponse;
import cl.duoc.huertohogar.dto.LoginRequest;
import cl.duoc.huertohogar.dto.RefreshRequest;
import cl.duoc.huertohogar.dto.RegistroRequest;
import cl.duoc.huertohogar.dto.UsuarioDto;
import cl.duoc.huertohogar.servicio.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Login, registro, renovacion y cierre de sesion.
// Authentication = usuario que dejo JwtFiltro; getName() devuelve su correo.
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticacion", description = "Registro, login y manejo de tokens JWT")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una cuenta de cliente")
    public UsuarioDto registrar(@Valid @RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesion y entrega el token de acceso y el de renovacion")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.iniciarSesion(datos);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Entrega tokens nuevos a cambio de un token de renovacion valido")
    public AuthResponse renovar(@Valid @RequestBody RefreshRequest datos) {
        return authService.renovar(datos.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cierra la sesion y anula todos los tokens del usuario")
    public void logout(@Parameter(hidden = true) Authentication autenticacion) {
        authService.cerrarSesion(autenticacion.getName());
    }

    @GetMapping("/yo")
    @Operation(summary = "Devuelve el usuario dueno del token (se usa al recargar la pagina)")
    public UsuarioDto yo(@Parameter(hidden = true) Authentication autenticacion) {
        return authService.usuarioActual(autenticacion.getName());
    }
}
