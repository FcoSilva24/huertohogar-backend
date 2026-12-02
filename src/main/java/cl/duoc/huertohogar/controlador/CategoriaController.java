package cl.duoc.huertohogar.controlador;

import cl.duoc.huertohogar.dto.CategoriaDto;
import cl.duoc.huertohogar.servicio.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorias", description = "Categorias del catalogo")
public class CategoriaController {
    private final ProductoService productoService;

    public CategoriaController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Lista las categorias. Publico.")
    public List<CategoriaDto> listar() {
        return productoService.listarCategorias();
    }
}
