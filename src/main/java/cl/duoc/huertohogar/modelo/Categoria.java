package cl.duoc.huertohogar.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Tabla categorias: frutas, verduras y organicos.
@Entity
@Table(name = "categorias")
public class Categoria {
    @Id
    @Column(length = 30)
    private String codigo;

    @Column(nullable = false, length = 60)
    private String nombre;

    // JPA necesita un constructor vacio.
    protected Categoria() {
    }

    public Categoria(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
