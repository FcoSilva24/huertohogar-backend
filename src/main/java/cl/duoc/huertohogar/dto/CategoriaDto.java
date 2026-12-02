package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.modelo.Categoria;

// DTO: la forma del JSON. Separa lo que viaja por la red de las entidades.
public record CategoriaDto(String codigo, String nombre) {
    public static CategoriaDto desde(Categoria categoria) {
        return new CategoriaDto(categoria.getCodigo(), categoria.getNombre());
    }
}
