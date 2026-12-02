package cl.duoc.huertohogar.controlador;

import cl.duoc.huertohogar.dto.CambiarRolRequest;
import cl.duoc.huertohogar.dto.UsuarioDto;
import cl.duoc.huertohogar.servicio.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Todo este controlador es solo para ADMINISTRADOR (ver SecurityConfig).
@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Gestion de cuentas y roles (solo ADMINISTRADOR)")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Lista todas las cuentas")
    public List<UsuarioDto> listar() {
        return usuarioService.listar();
    }

    @PutMapping("/{id}/rol")
    @Operation(summary = "Cambia el rol de un usuario")
    public UsuarioDto cambiarRol(@PathVariable("id") Long id, @Valid @RequestBody CambiarRolRequest datos,
                                 @Parameter(hidden = true) Authentication autenticacion) {
        return usuarioService.cambiarRol(id, datos.rol(), autenticacion.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina una cuenta sin pedidos")
    public void eliminar(@PathVariable("id") Long id, @Parameter(hidden = true) Authentication autenticacion) {
        usuarioService.eliminar(id, autenticacion.getName());
    }
}
