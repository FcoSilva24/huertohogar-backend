package cl.duoc.huertohogar.config;

import cl.duoc.huertohogar.modelo.Categoria;
import cl.duoc.huertohogar.modelo.Producto;
import cl.duoc.huertohogar.modelo.Rol;
import cl.duoc.huertohogar.modelo.Usuario;
import cl.duoc.huertohogar.repositorio.CategoriaRepository;
import cl.duoc.huertohogar.repositorio.ProductoRepository;
import cl.duoc.huertohogar.repositorio.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Carga productos y cuentas de prueba solo si las tablas estan vacias.
@Component
public class DatosIniciales implements CommandLineRunner {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(CategoriaRepository categorias, ProductoRepository productos,
                          UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.categorias = categorias;
        this.productos = productos;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categorias.count() == 0) {
            categorias.saveAll(List.of(
                    new Categoria("frutas", "Frutas Frescas"),
                    new Categoria("verduras", "Verduras Organicas"),
                    new Categoria("organicos", "Productos Organicos")));
        }

        if (productos.count() == 0) {
            Categoria frutas = categorias.getReferenceById("frutas");
            Categoria verduras = categorias.getReferenceById("verduras");
            Categoria organicos = categorias.getReferenceById("organicos");

            productos.saveAll(List.of(
                    new Producto("FR001", "Manzanas Fuji", frutas, 1200, "malla de 1 kilo", 150, "/img/manzana.jpg"),
                    new Producto("FR002", "Platanos Cavendish", frutas, 800, "kilo", 250, "/img/platano.jpg"),
                    new Producto("FR003", "Naranjas Valencia", frutas, 1000, "malla de 2 kilos", 200, "/img/naranja.jpg"),
                    new Producto("VR001", "Zanahorias organicas", verduras, 900, "malla de 1 kilo", 100, "/img/zanahorias.jpg"),
                    new Producto("VR002", "Lechuga organica", verduras, 790, "unidad", 80, "/img/lechuga.jpg"),
                    new Producto("VR003", "Papas", verduras, 1590, "malla de 2 kilos", 120, "/img/papa.jpg"),
                    new Producto("PO001", "Tomates organicos", organicos, 2490, "kilo", 60, "/img/tomate.jpg"),
                    new Producto("PO002", "Palta Hass", organicos, 3290, "malla de 1 kilo", 45, "/img/palta.jpg")));
        }

        if (usuarios.count() == 0) {
            usuarios.saveAll(List.of(
                    new Usuario("Francisco", "Silva", "admin@duoc.cl",
                            passwordEncoder.encode("admin123"), Rol.ADMINISTRADOR),
                    new Usuario("Francisca", "Silva", "vendedor@duoc.cl",
                            passwordEncoder.encode("venta123"), Rol.VENDEDOR),
                    new Usuario("Tomas", "Rojas", "tomas.rojas@duoc.cl",
                            passwordEncoder.encode("venta456"), Rol.VENDEDOR),
                    new Usuario("Josefa", "Munoz", "cliente@gmail.com",
                            passwordEncoder.encode("cliente1"), Rol.CLIENTE),
                    new Usuario("Camila", "Fuentes", "camila.fuentes@gmail.com",
                            passwordEncoder.encode("camila1"), Rol.CLIENTE),
                    new Usuario("Benjamin", "Castro", "benjamin.castro@gmail.com",
                            passwordEncoder.encode("benja123"), Rol.CLIENTE),
                    new Usuario("Valentina", "Soto", "valentina.soto@duoc.cl",
                            passwordEncoder.encode("vale1234"), Rol.CLIENTE),
                    new Usuario("Carolina", "Perez", "carolina.perez@profesor.duoc.cl",
                            passwordEncoder.encode("profe123"), Rol.CLIENTE)));
        }
    }
}
