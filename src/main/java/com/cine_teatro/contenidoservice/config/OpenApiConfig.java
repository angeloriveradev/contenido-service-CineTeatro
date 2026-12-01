package com.cine_teatro.contenidoservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenApiConfig — metadatos de la documentación Swagger del servicio de contenido.
 * La URL del servidor es relativa ("/"): se resuelve contra la URL desde donde se
 * sirve la especificación (el gateway), de modo que "Try it out" siempre pasa por
 * la puerta de entrada y no por el puerto interno del microservicio.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Contenido — Cine & Teatro")
                        .version("1.0")
                        .description("Catálogo de películas y obras de teatro: consulta, CRUD y destacados del carrusel.")
                        .contact(new Contact().name("Equipo Cine & Teatro")))
                .servers(List.of(new Server().url("/")));
    }
}
