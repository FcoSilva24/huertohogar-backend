package cl.duoc.huertohogar.seguridad;

import cl.duoc.huertohogar.dto.ErrorRespuesta;
import cl.duoc.huertohogar.repositorio.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;

// Reglas de acceso de toda la API: quien puede usar cada endpoint.
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final String ADMIN = "ADMINISTRADOR";
    private static final String VENDEDOR = "VENDEDOR";
    private static final String CLIENTE = "CLIENTE";

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http,
                                                 JwtService jwtService,
                                                 UsuarioRepository usuarioRepository,
                                                 ObjectMapper objectMapper) throws Exception {
        http
                // CSRF no aplica: el token va en la cabecera, no en cookies.
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                // STATELESS: el servidor no guarda sesiones.
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/registro", "/api/v1/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/productos/**", "/api/v1/categorias/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/productos/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/productos/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/productos/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/api/v1/pedidos").hasAnyRole(ADMIN, VENDEDOR)
                        // Comprar: el vendedor solo mira productos y pedidos.
                        .requestMatchers(HttpMethod.POST, "/api/v1/pedidos").hasAnyRole(ADMIN, CLIENTE)
                        .requestMatchers("/api/v1/usuarios/**").hasRole(ADMIN)
                        // Todo lo demas exige sesion.
                        .anyRequest().authenticated())
                .exceptionHandling(errores -> errores
                        // 401: sin token o vencido.
                        .authenticationEntryPoint((req, res, e) -> escribirError(objectMapper, res, 401,
                                "Debes iniciar sesion para acceder a este recurso."))
                        // 403: con sesion, pero sin el rol necesario.
                        .accessDeniedHandler((req, res, e) -> escribirError(objectMapper, res, 403,
                                "Tu perfil no tiene permiso para realizar esta accion.")))
                .addFilterBefore(new JwtFiltro(jwtService, usuarioRepository),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // BCrypt: hash con sal aleatoria.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // CORS: permite que React (localhost:5173) llame al backend en desarrollo.
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.origenes}") List<String> origenes) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origenes);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/v1/**", config);
        return fuente;
    }

    private static void escribirError(ObjectMapper objectMapper, HttpServletResponse respuesta,
                                      int estado, String mensaje) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        respuesta.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(respuesta.getOutputStream(), ErrorRespuesta.de(estado, mensaje));
    }
}
