package cl.duoc.huertohogar.repositorio;

import cl.duoc.huertohogar.modelo.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioCorreoIgnoreCaseOrderByFechaDesc(String correo);

    List<Pedido> findAllByOrderByFechaDesc();

    boolean existsByUsuarioId(Long usuarioId);
}
