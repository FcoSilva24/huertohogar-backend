package cl.duoc.huertohogar.repositorio;

import cl.duoc.huertohogar.modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Spring Data arma el SQL a partir del nombre del metodo.
public interface ProductoRepository extends JpaRepository<Producto, String> {
    List<Producto> findAllByOrderByCodigoAsc();

    List<Producto> findByCategoriaCodigoOrderByCodigoAsc(String codigoCategoria);
}
