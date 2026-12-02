package cl.duoc.huertohogar.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// Swagger: titulo de la API y boton Authorize para pegar el token.
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API Huerto Hogar",
                version = "1.0",
                description = "Catalogo, carrito, pedidos y usuarios de la tienda Huerto Hogar. "
                        + "Para probar rutas protegidas: haz login, copia el accessToken y pegalo en Authorize.",
                contact = @Contact(name = "Grupo Briones Silva Torres - DSY1104 Duoc UC")),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
