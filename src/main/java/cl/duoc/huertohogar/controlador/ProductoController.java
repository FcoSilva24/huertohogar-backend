package cl.duoc.huertohogar.controlador;

import cl.duoc.huertohogar.dto.ProductoDto;
import cl.duoc.huertohogar.dto.ProductoRequest;
import cl.duoc.huertohogar.servicio.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// CRUD de productos: GET lee, POST crea, PUT actualiza, DELETE elimina.
@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catalogo de la tienda (CRUD)")
public class ProductoController {
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Lista los productos. Publico.")
    public List<ProductoDto> listar(@RequestParam(name = "categoria", required = false) String categoria) {
        return productoService.listar(categoria);
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Obtiene un producto por su codigo. Publico.")
    public ProductoDto obtener(@PathVariable("codigo") String codigo) {
        return productoService.obtener(codigo);
    }

    @PostMapping
    @Operation(summary = "Crea un producto. Requiere ADMINISTRADOR o VENDEDOR.")
    public ResponseEntity<ProductoDto> crear(@Valid @RequestBody ProductoRequest datos) {
        ProductoDto creado = productoService.crear(datos);
        // 201 Created con la cabecera Location del producto nuevo.
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{codigo}").buildAndExpand(creado.codigo()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Actualiza un producto. Requiere ADMINISTRADOR o VENDEDOR.")
    public ProductoDto actualizar(@PathVariable("codigo") String codigo, @Valid @RequestBody ProductoRequest datos) {
        return productoService.actualizar(codigo, datos);
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un producto sin ventas. Requiere ADMINISTRADOR.")
    public void eliminar(@PathVariable("codigo") String codigo) {
        productoService.eliminar(codigo);
    }
}
