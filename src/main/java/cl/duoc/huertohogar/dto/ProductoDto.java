package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.modelo.Producto;

public record ProductoDto(
        String codigo,
        String nombre,
        String categoria,
        String categoriaNombre,
        Integer precio,
        String formato,
        Integer stock,
        String imagen) {
    public static ProductoDto desde(Producto p) {
        return new ProductoDto(
                p.getCodigo(),
                p.getNombre(),
                p.getCategoria().getCodigo(),
                p.getCategoria().getNombre(),
                p.getPrecio(),
                p.getFormato(),
                p.getStock(),
                p.getImagen());
    }
}
