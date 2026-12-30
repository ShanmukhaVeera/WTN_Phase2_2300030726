package com.wtn.openapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI studentOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Student Management REST API")
                .version("1.0.0")
                .description("Wipro TalentNext Day 06 – Documented Student CRUD APIs using Springdoc OpenAPI 3 / Swagger UI")
                .contact(new Contact().name("WTN Training").email("support@wtn.edu")));
    }
}
