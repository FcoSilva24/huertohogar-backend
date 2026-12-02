package cl.duoc.huertohogar.seguridad;

import cl.duoc.huertohogar.modelo.Rol;
import cl.duoc.huertohogar.modelo.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Pruebas de JWT, sin Spring ni base de datos.
class JwtServiceTest {
    private static final String SECRETO = "Q8vhaaklUFsCSo6gbJSJOSGnXJYdojywuZoWYRYHno4k5tEeS0l5dO5f9XDH4spE";

    private final JwtService jwtService = new JwtService(SECRETO, 60_000, 120_000);
    private final Usuario cliente = new Usuario("Ana", "Perez", "ana@gmail.com", "hash", Rol.CLIENTE);

    @Test
    void unTokenDeAccesoValidoSeLeeCorrectamente() {
        Claims claims = jwtService.validar(jwtService.generarTokenAcceso(cliente), JwtService.TIPO_ACCESO);

        assertEquals("ana@gmail.com", claims.getSubject());
        assertEquals("CLIENTE", claims.get("rol", String.class));
    }

    @Test
    void unTokenAlteradoSeRechaza() {
        // Copia el contenido de un token de admin con otra firma: debe rechazarse.
        Usuario admin = new Usuario("Francisco", "Silva", "admin@duoc.cl", "hash", Rol.ADMINISTRADOR);
        String[] partesCliente = jwtService.generarTokenAcceso(cliente).split("\\.");
        String[] partesAdmin = jwtService.generarTokenAcceso(admin).split("\\.");
        String falsificado = partesAdmin[0] + "." + partesAdmin[1] + "." + partesCliente[2];

        assertThrows(JwtException.class, () -> jwtService.validar(falsificado, JwtService.TIPO_ACCESO));
    }

    @Test
    void elTokenDeRenovacionNoSirveComoTokenDeAcceso() {
        String refresco = jwtService.generarTokenRefresco(cliente);

        assertThrows(JwtException.class, () -> jwtService.validar(refresco, JwtService.TIPO_ACCESO));
    }

    @Test
    void unTokenVencidoSeRechaza() {
        JwtService serviceQueVenceAlInstante = new JwtService(SECRETO, -1000, -1000);
        String token = serviceQueVenceAlInstante.generarTokenAcceso(cliente);

        assertThrows(JwtException.class, () -> jwtService.validar(token, JwtService.TIPO_ACCESO));
    }

    @Test
    void alCerrarSesionLosTokensAnterioresDejanDeServir() {
        Claims claims = jwtService.validar(jwtService.generarTokenAcceso(cliente), JwtService.TIPO_ACCESO);
        assertTrue(jwtService.versionVigente(claims, cliente));

        cliente.invalidarTokens();

        assertFalse(jwtService.versionVigente(claims, cliente));
    }
}
