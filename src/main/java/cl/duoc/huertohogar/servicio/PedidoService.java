package cl.duoc.huertohogar.servicio;

import cl.duoc.huertohogar.dto.LineaPedidoRequest;
import cl.duoc.huertohogar.dto.PedidoDto;
import cl.duoc.huertohogar.dto.PedidoRequest;
import cl.duoc.huertohogar.excepcion.RecursoNoEncontradoException;
import cl.duoc.huertohogar.excepcion.ReglaNegocioException;
import cl.duoc.huertohogar.modelo.DetallePedido;
import cl.duoc.huertohogar.modelo.Pedido;
import cl.duoc.huertohogar.modelo.Producto;
import cl.duoc.huertohogar.modelo.Usuario;
import cl.duoc.huertohogar.repositorio.PedidoRepository;
import cl.duoc.huertohogar.repositorio.ProductoRepository;
import cl.duoc.huertohogar.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Reglas de la compra: stock, precio desde la base, envio y descuento de stock.
// @Transactional: si una linea falla, no se guarda nada.
@Service
@Transactional
public class PedidoService {
    public static final int COSTO_ENVIO = 2000;
    public static final int MONTO_ENVIO_GRATIS = 20000;

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public PedidoService(PedidoRepository pedidos, ProductoRepository productos, UsuarioRepository usuarios) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    public PedidoDto crear(String correoCliente, PedidoRequest datos) {
        Usuario cliente = usuarios.findByCorreoIgnoreCase(correoCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + correoCliente + "."));

        // El mismo producto en dos lineas: se suman las cantidades.
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (LineaPedidoRequest linea : datos.lineas()) {
            cantidades.merge(linea.codigo().trim().toUpperCase(), linea.cantidad(), Integer::sum);
        }

        Pedido pedido = new Pedido(cliente, LocalDateTime.now());
        int subtotal = 0;

        for (Map.Entry<String, Integer> entrada : cantidades.entrySet()) {
            String codigo = entrada.getKey();
            int cantidad = entrada.getValue();

            Producto producto = productos.findById(codigo)
                    .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto " + codigo + "."));

            if (cantidad > producto.getStock()) {
                throw new ReglaNegocioException("Stock insuficiente para " + producto.getNombre()
                        + ": quedan " + producto.getStock() + " unidades.");
            }

            producto.setStock(producto.getStock() - cantidad);

            DetallePedido detalle = new DetallePedido(producto, cantidad, producto.getPrecio());
            pedido.agregarDetalle(detalle);
            subtotal += detalle.getSubtotal();
        }

        pedido.fijarMontos(subtotal, calcularEnvio(subtotal));
        return PedidoDto.desde(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoDto> listarDelCliente(String correoCliente) {
        return pedidos.findByUsuarioCorreoIgnoreCaseOrderByFechaDesc(correoCliente)
                .stream().map(PedidoDto::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoDto> listarTodos() {
        return pedidos.findAllByOrderByFechaDesc().stream().map(PedidoDto::desde).toList();
    }

    // Envio de $2.000, gratis desde $20.000.
    public static int calcularEnvio(int subtotal) {
        return subtotal >= MONTO_ENVIO_GRATIS ? 0 : COSTO_ENVIO;
    }
}
