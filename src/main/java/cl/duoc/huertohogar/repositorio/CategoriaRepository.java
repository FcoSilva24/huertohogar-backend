package cl.duoc.huertohogar.repositorio;

import cl.duoc.huertohogar.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository ya trae findAll, findById, save, deleteById...
public interface CategoriaRepository extends JpaRepository<Categoria, String> {
}
