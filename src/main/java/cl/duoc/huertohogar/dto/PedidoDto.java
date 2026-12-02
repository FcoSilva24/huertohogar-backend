package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.modelo.Pedido;

import java.time.LocalDateTime;
import java.util.List;

public record PedidoDto(
        Long id,
        LocalDateTime fecha,
        String cliente,
        Integer subtotal,
        Integer envio,
        Integer total,
        List<LineaPedidoDto> lineas) {
    public static PedidoDto desde(Pedido p) {
        return new PedidoDto(
                p.getId(),
                p.getFecha(),
                p.getUsuario().getCorreo(),
                p.getSubtotal(),
                p.getEnvio(),
                p.getTotal(),
                p.getDetalles().stream().map(LineaPedidoDto::desde).toList());
    }
}
