package com.example.itdept.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("IT Department System API")
                        .version("1.0.0")
                        .description("""
                                REST API for IT Department and Employee Management System.
                                
                                **Authentication:**
                                1. Register via `POST /api/auth/register`
                                2. Login via `POST /api/auth/login` — returns a JWT token
                                3. Click **Authorize** button above and paste: `Bearer <your_token>`
                                
                                **Default credentials (seeded on startup):**
                                - Admin: `admin` / `12345678`
                                - User:  `user`  / `12345678`
                                """)
                        .contact(new Contact()
                                .name("IT Department System")
                                .email("admin@itdept.local")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .name("Authorization")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT token: Bearer <token>")
                        ))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
