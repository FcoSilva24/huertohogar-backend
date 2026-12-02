package cl.duoc.huertohogar.servicio;

import cl.duoc.huertohogar.dto.UsuarioDto;
import cl.duoc.huertohogar.excepcion.RecursoNoEncontradoException;
import cl.duoc.huertohogar.excepcion.ReglaNegocioException;
import cl.duoc.huertohogar.modelo.Rol;
import cl.duoc.huertohogar.modelo.Usuario;
import cl.duoc.huertohogar.repositorio.PedidoRepository;
import cl.duoc.huertohogar.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;

    public UsuarioService(UsuarioRepository usuarios, PedidoRepository pedidos) {
        this.usuarios = usuarios;
        this.pedidos = pedidos;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listar() {
        return usuarios.findAll().stream().map(UsuarioDto::desde).toList();
    }

    // El administrador no puede cambiarse su propio rol.
    public UsuarioDto cambiarRol(Long id, Rol nuevoRol, String correoQuienPide) {
        Usuario usuario = buscar(id);
        impedirQueSeaElMismo(usuario, correoQuienPide, "cambiar tu propio rol");

        usuario.setRol(nuevoRol);
        // Se anulan sus tokens porque cambio el rol.
        usuario.invalidarTokens();
        return UsuarioDto.desde(usuario);
    }

    public void eliminar(Long id, String correoQuienPide) {
        Usuario usuario = buscar(id);
        impedirQueSeaElMismo(usuario, correoQuienPide, "eliminar tu propia cuenta");

        if (pedidos.existsByUsuarioId(id)) {
            throw new ReglaNegocioException("No se puede eliminar a " + usuario.getCorreo()
                    + " porque tiene pedidos registrados.");
        }
        usuarios.delete(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id + "."));
    }

    private static void impedirQueSeaElMismo(Usuario usuario, String correoQuienPide, String accion) {
        if (usuario.getCorreo().equalsIgnoreCase(correoQuienPide)) {
            throw new ReglaNegocioException("No puedes " + accion + ".");
        }
    }
}
