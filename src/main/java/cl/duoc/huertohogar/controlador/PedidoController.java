package cl.duoc.huertohogar.controlador;

import cl.duoc.huertohogar.dto.PedidoDto;
import cl.duoc.huertohogar.dto.PedidoRequest;
import cl.duoc.huertohogar.servicio.PedidoService;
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

import java.util.List;

// El cliente del pedido sale del token, no del cuerpo de la peticion.
@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos", description = "Compra del carrito e historial")
public class PedidoController {
    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Confirma una compra: valida stock, calcula envio y descuenta stock")
    public PedidoDto crear(@Valid @RequestBody PedidoRequest datos,
                           @Parameter(hidden = true) Authentication autenticacion) {
        return pedidoService.crear(autenticacion.getName(), datos);
    }

    @GetMapping("/mis-pedidos")
    @Operation(summary = "Pedidos del usuario con sesion iniciada")
    public List<PedidoDto> misPedidos(@Parameter(hidden = true) Authentication autenticacion) {
        return pedidoService.listarDelCliente(autenticacion.getName());
    }

    @GetMapping
    @Operation(summary = "Todos los pedidos. Requiere ADMINISTRADOR o VENDEDOR.")
    public List<PedidoDto> todos() {
        return pedidoService.listarTodos();
    }
}
