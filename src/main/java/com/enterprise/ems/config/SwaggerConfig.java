package com.enterprise.ems.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger OpenAPI Configuration.
 * Configures the interactive documentation UI and defines security schemes
 * so users can authorize and execute JWT-protected endpoints inside Swagger.
 */
@Configuration
public class SwaggerConfig {

    /**
     * Builds custom OpenAPI bean containing application metadata
     * and registers Bearer JWT authorization globally.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        
        return new OpenAPI()
                // Configure security requirement globally for all endpoints
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        // Configure Bearer JWT security scheme definition
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT Token here to authorize access.")
                        )
                )
                .info(new Info()
                        .title("Employee Management System API")
                        .version("1.0.0")
                        .description("Enterprise Spring Boot 3.x REST API for managing employees with JWT authentication and Role-Based Authorization.")
                        .contact(new Contact()
                                .name("Senior Java Full Stack Developer")
                                .email("senior.dev@enterprise.com")
                        )
                );
    }
}
