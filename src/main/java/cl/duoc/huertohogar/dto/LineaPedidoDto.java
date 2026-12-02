package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.modelo.DetallePedido;

public record LineaPedidoDto(
        String codigo,
        String nombre,
        Integer cantidad,
        Integer precioUnitario,
        Integer subtotal) {
    public static LineaPedidoDto desde(DetallePedido d) {
        return new LineaPedidoDto(
                d.getProducto().getCodigo(),
                d.getProducto().getNombre(),
                d.getCantidad(),
                d.getPrecioUnitario(),
                d.getSubtotal());
    }
}
