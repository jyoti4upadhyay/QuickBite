package com.quickbite.auth.config;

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

/**
 * Production-Ready Swagger / OpenAPI 3 Configuration — AuthService
 *
 * ⚠️  IMPORTANT: The original code had TWO @Configuration classes both
 *     registering a @Bean named "customOpenAPI" → Spring would throw a
 *     duplicate bean name conflict.
 *     SwaggerConfig.java and SwaggerSecurityConfig.java are MERGED here.
 *
 * Access UI at: http://localhost:8081/swagger-ui/index.html
 */
@Configuration
public class SwaggerConfig {

    @Value("${swagger.server-url:http://localhost:8081}")
    private String serverUrl;

    private static final String BEARER_AUTH = "BearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                // ── Metadata ─────────────────────────────────────────────
                .info(new Info()
                        .title("QuickBite — Auth Service API")
                        .version("1.0.0")
                        .description(
                                "Authentication & Authorization API for QuickBite. " +
                                        "Handles user registration, login, token refresh, " +
                                        "OAuth2 (Google / GitHub), and profile management.\n\n" +
                                        "**To authenticate:** call `POST /api/auth/login`, " +
                                        "copy the `accessToken`, click **Authorize** above and " +
                                        "paste `Bearer <token>`."
                        )
                        .contact(new Contact()
                                .name("QuickBite Team")
                                .email("dev@quickbite.com")
                                .url("https://quickbite.com")
                        )
                        .license(new License()
                                .name("Proprietary")
                                .url("https://quickbite.com/license")
                        )
                )

                // ── Servers ────────────────────────────────────────────────
                .servers(List.of(
                        new Server().url(serverUrl).description("Current Environment"),
                        new Server().url("http://localhost:8081").description("Local Development"),
                        new Server().url("https://api.quickbite.com").description("Production")
                ))

                // ── Apply JWT security globally ───────────────────────────
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))

                // ── Define the JWT Bearer scheme ──────────────────────────
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH,
                                new SecurityScheme()
                                        .name(BEARER_AUTH)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description(
                                                "Enter JWT token as: **Bearer &lt;token&gt;**\n\n" +
                                                        "Get token from `POST /api/auth/login`."
                                        )
                        )
                );
    }
}
