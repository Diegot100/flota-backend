package cl.transportesrapido.flota.common.openapi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI flotaOpenAPI(@Value("${spring.application.name}") String servicio) {
        return new OpenAPI()
                .info(new Info()
                        .title("Transportes Rápido - " + servicio)
                        .version("2.0.0")
                        .description("Microservicio del sistema de control de flota. Para probar los endpoints protegidos: inicia sesión en el servicio de autenticación, copia el accessToken y pégalo en el botón Authorize.")
                        .contact(new Contact().name("Raíces Informáticas")))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
    }
}
