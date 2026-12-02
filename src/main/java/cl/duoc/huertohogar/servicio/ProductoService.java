package cl.duoc.huertohogar.servicio;

import cl.duoc.huertohogar.dto.CategoriaDto;
import cl.duoc.huertohogar.dto.ProductoDto;
import cl.duoc.huertohogar.dto.ProductoRequest;
import cl.duoc.huertohogar.excepcion.RecursoNoEncontradoException;
import cl.duoc.huertohogar.excepcion.ReglaNegocioException;
import cl.duoc.huertohogar.modelo.Categoria;
import cl.duoc.huertohogar.modelo.Producto;
import cl.duoc.huertohogar.repositorio.CategoriaRepository;
import cl.duoc.huertohogar.repositorio.DetallePedidoRepository;
import cl.duoc.huertohogar.repositorio.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// El controlador llama al servicio y el servicio a los repositorios.
@Service
@Transactional
public class ProductoService {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final DetallePedidoRepository detalles;

    public ProductoService(ProductoRepository productos, CategoriaRepository categorias,
                           DetallePedidoRepository detalles) {
        this.productos = productos;
        this.categorias = categorias;
        this.detalles = detalles;
    }

    @Transactional(readOnly = true)
    public List<ProductoDto> listar(String categoria) {
        List<Producto> encontrados = (categoria == null || categoria.isBlank())
                ? productos.findAllByOrderByCodigoAsc()
                : productos.findByCategoriaCodigoOrderByCodigoAsc(categoria);

        return encontrados.stream().map(ProductoDto::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoDto obtener(String codigo) {
        return ProductoDto.desde(buscar(codigo));
    }

    public ProductoDto crear(ProductoRequest datos) {
        String codigo = normalizarCodigo(datos.codigo());

        if (productos.existsById(codigo)) {
            throw new ReglaNegocioException("Ya existe un producto con el codigo " + codigo + ".");
        }

        Producto nuevo = new Producto(
                codigo,
                datos.nombre().trim(),
                buscarCategoria(datos.categoria()),
                datos.precio(),
                datos.formato().trim(),
                datos.stock(),
                datos.imagen());

        return ProductoDto.desde(productos.save(nuevo));
    }

    // El codigo no cambia: es la llave primaria.
    public ProductoDto actualizar(String codigo, ProductoRequest datos) {
        Producto producto = buscar(codigo);

        producto.setNombre(datos.nombre().trim());
        producto.setCategoria(buscarCategoria(datos.categoria()));
        producto.setPrecio(datos.precio());
        producto.setFormato(datos.formato().trim());
        producto.setStock(datos.stock());
        producto.setImagen(datos.imagen());

        return ProductoDto.desde(producto);
    }

    // No se borra si ya se vendio, para no perder el historial.
    public void eliminar(String codigo) {
        Producto producto = buscar(codigo);

        if (detalles.existsByProductoCodigo(producto.getCodigo())) {
            throw new ReglaNegocioException("El producto " + producto.getNombre()
                    + " ya tiene ventas registradas. En vez de eliminarlo, deja su stock en 0.");
        }
        productos.delete(producto);
    }

    @Transactional(readOnly = true)
    public List<CategoriaDto> listarCategorias() {
        return categorias.findAll().stream().map(CategoriaDto::desde).toList();
    }

    private Producto buscar(String codigo) {
        return productos.findById(normalizarCodigo(codigo))
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto " + codigo + "."));
    }

    private Categoria buscarCategoria(String codigo) {
        return categorias.findById(codigo.trim().toLowerCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoria " + codigo + "."));
    }

    private static String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase();
    }
}
