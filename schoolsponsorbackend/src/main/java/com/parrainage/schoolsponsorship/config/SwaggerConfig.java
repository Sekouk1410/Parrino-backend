package com.parrainage.schoolsponsorship.config;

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

/**
 * Configuration Swagger/OpenAPI pour la documentation de l'API
 */
@Configuration
public class SwaggerConfig {

    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    @Value("${app.description}")
    private String appDescription;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(appName + " API")
                        .version(appVersion)
                        .description(appDescription + 
                            "\n\nAPI REST complète pour la gestion du parrainage scolaire avec intégration Mobile Money." +
                            "\n\n**Fonctionnalités principales :**" +
                            "\n- Authentification JWT sécurisée" +
                            "\n- Gestion des utilisateurs (parrains, écoles, parents, admins)" +
                            "\n- Système de parrainage complet" +
                            "\n- Paiements via Mobile Money (Orange Money, Moov Money)" +
                            "\n- Suivi des dépenses avec justificatifs" +
                            "\n- Rapports scolaires automatisés" +
                            "\n- Notifications multi-canaux (Email, SMS)" +
                            "\n- Gestion des fichiers et documents" +
                            "\n\n**Sécurité :**" +
                            "\nToutes les routes sont sécurisées par JWT. Utilisez le token d'authentification dans le header Authorization: Bearer {token}")
                        .contact(new Contact()
                                .name("Équipe de développement")
                                .email("dev@parrainage-scolaire.com")
                                .url("https://www.parrainage-scolaire.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080/api/v1")
                                .description("Serveur de développement local"),
                        new Server()
                                .url("https://api.parrainage-scolaire.com/api/v1")
                                .description("Serveur de production")
                ))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Token JWT pour l'authentification. Format: Bearer {token}")));
    }
}