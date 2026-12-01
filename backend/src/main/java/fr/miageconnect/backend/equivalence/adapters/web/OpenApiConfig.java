package fr.miageconnect.backend.equivalence.adapters.web;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI miageConnectOpenApi() {
        return new OpenAPI().info(new Info().title("MIAGE Connect API").version("v1").description("Recherche de matières équivalentes entre universités."));
    }
}