package cl.duoc.huertohogar.seguridad;

import cl.duoc.huertohogar.repositorio.UsuarioRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// Corre en cada peticion: lee el token, lo verifica y carga al usuario.
// El rol se toma de la base, no del token. Sin token, la peticion sigue anonima.
public class JwtFiltro extends OncePerRequestFilter {
    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtFiltro(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain cadena) throws ServletException, IOException {
        String cabecera = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (cabecera != null && cabecera.startsWith(PREFIJO)) {
            String token = cabecera.substring(PREFIJO.length());
            try {
                Claims claims = jwtService.validar(token, JwtService.TIPO_ACCESO);

                usuarioRepository.findByCorreoIgnoreCase(claims.getSubject())
                        .filter(usuario -> jwtService.versionVigente(claims, usuario))
                        .ifPresent(usuario -> {
                            var permisos = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
                            var autenticacion = new UsernamePasswordAuthenticationToken(
                                    usuario.getCorreo(), null, permisos);
                            SecurityContextHolder.getContext().setAuthentication(autenticacion);
                        });
            } catch (JwtException | IllegalArgumentException e) {
                // Token vencido o alterado: la peticion sigue como anonima.
                SecurityContextHolder.clearContext();
            }
        }

        cadena.doFilter(request, response);
    }
}
