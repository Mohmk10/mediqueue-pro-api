package com.mediqueue.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("MediQueue Pro API")
                        .version("1.0.0")
                        .description("""
                                API de gestion de rendez-vous médicaux avec:
                                - File d'attente virtuelle en temps réel
                                - Prédiction des no-shows par ML
                                - Pré-consultation digitale
                                - Système de rappels multi-canaux
                                """)
                        .contact(new Contact()
                                .name("Mohamed Makan")
                                .email("contact@mediqueue.pro"))
                        .license(new License()
                                .name("Propriétaire")
                                .url("https://mediqueue.pro")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080" + contextPath)
                                .description("Serveur de développement"),
                        new Server()
                                .url("https://api.mediqueue.pro" + contextPath)
                                .description("Serveur de production")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token d'authentification")));
    }

}
