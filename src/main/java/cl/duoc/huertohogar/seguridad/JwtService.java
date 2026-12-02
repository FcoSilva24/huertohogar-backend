package cl.duoc.huertohogar.seguridad;

import cl.duoc.huertohogar.modelo.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

// Genera y verifica los JWT, firmados con HMAC-SHA256.
// Acceso: 15 min. Refresco: 7 dias, solo para pedir uno nuevo.
@Service
public class JwtService {
    public static final String TIPO_ACCESO = "acceso";
    public static final String TIPO_REFRESCO = "refresco";

    private static final String CLAIM_ROL = "rol";
    private static final String CLAIM_TIPO = "tipo";
    private static final String CLAIM_VERSION = "ver";

    private final SecretKey clave;
    private final long expiracionAccesoMs;
    private final long expiracionRefrescoMs;

    public JwtService(@Value("${jwt.secreto}") String secreto,
                      @Value("${jwt.expiracion-acceso-ms}") long expiracionAccesoMs,
                      @Value("${jwt.expiracion-refresco-ms}") long expiracionRefrescoMs) {
        // HMAC-SHA256 exige una clave de al menos 256 bits.
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto));
        this.expiracionAccesoMs = expiracionAccesoMs;
        this.expiracionRefrescoMs = expiracionRefrescoMs;
    }

    public String generarTokenAcceso(Usuario usuario) {
        return construir(usuario, TIPO_ACCESO, expiracionAccesoMs);
    }

    public String generarTokenRefresco(Usuario usuario) {
        return construir(usuario, TIPO_REFRESCO, expiracionRefrescoMs);
    }

    public long getExpiracionAccesoSegundos() {
        return expiracionAccesoMs / 1000;
    }

    private String construir(Usuario usuario, String tipo, long duracionMs) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getCorreo())
                .claim(CLAIM_ROL, usuario.getRol().name())
                .claim(CLAIM_TIPO, tipo)
                .claim(CLAIM_VERSION, usuario.getVersionToken())
                .id(UUID.randomUUID().toString())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracionMs))
                .signWith(clave)
                .compact();
    }

    // Verifica firma, vencimiento y tipo; si algo falla lanza JwtException.
    public Claims validar(String token, String tipoEsperado) {
        Claims claims = Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        // Un token de refresco no sirve como token de acceso, ni al reves.
        if (!tipoEsperado.equals(claims.get(CLAIM_TIPO, String.class))) {
            throw new JwtException("El token no es del tipo esperado.");
        }
        return claims;
    }

    // Vale solo si su version coincide con la del usuario (el logout la sube).
    public boolean versionVigente(Claims claims, Usuario usuario) {
        Integer version = claims.get(CLAIM_VERSION, Integer.class);
        return version != null && version == usuario.getVersionToken();
    }
}
