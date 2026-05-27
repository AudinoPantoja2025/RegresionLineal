package com.regression.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Regresion API - Backend Hexagonal")
                        .version("1.0.0")
                        .description("API del servicio principal con persistencia poliglota " +
                                "(MongoDB para productos, Cassandra para personas) " +
                                "que delega analisis al backend Python.")
                        .contact(new Contact()
                                .name("Arquitectura Hexagonal")
                                .email("dev@regresion.com")));
    }
}
