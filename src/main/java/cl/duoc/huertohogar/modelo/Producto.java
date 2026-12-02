package cl.duoc.huertohogar.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Tabla productos. Muchos productos pertenecen a una categoria.
@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @Column(length = 10)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    // Llave foranea: columna categoria_codigo.
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_codigo")
    private Categoria categoria;

    @Column(nullable = false)
    private Integer precio;

    @Column(nullable = false, length = 50)
    private String formato;

    @Column(nullable = false)
    private Integer stock;

    @Column(length = 255)
    private String imagen;

    protected Producto() {
    }

    public Producto(String codigo, String nombre, Categoria categoria, Integer precio,
                    String formato, Integer stock, String imagen) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.formato = formato;
        this.stock = stock;
        this.imagen = imagen;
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

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Integer getPrecio() {
        return precio;
    }

    public void setPrecio(Integer precio) {
        this.precio = precio;
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        this.formato = formato;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
}
