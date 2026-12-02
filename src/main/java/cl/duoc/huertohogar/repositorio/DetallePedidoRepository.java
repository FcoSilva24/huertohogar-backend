package cl.duoc.huertohogar.repositorio;

import cl.duoc.huertohogar.modelo.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
    // Para no borrar un producto que ya se vendio.
    boolean existsByProductoCodigo(String codigoProducto);
}
