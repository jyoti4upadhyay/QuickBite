package com.quickbite.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * QuickBite API Gateway — single entry point for all microservices.
 *
 * Port          : 8080
 * Service Disc. : Eureka (lb:// prefix resolves service names)
 * Auth          : JWT validated in AuthenticationFilter (global)
 * Rate Limiting : Redis-backed token bucket per client IP
 * Fault Tol.    : Resilience4j circuit breakers on every route
 * CORS          : Configured globally in application.yml
 *
 * Route overview:
 *   /api/v1/auth/**          → auth-service        (8081)
 *   /api/v1/restaurants/**   → restaurant-service  (8082)
 *   /api/v1/menu/**          → menu-service        (8083)
 *   /api/v1/cart/**          → cart-service        (8084)
 *   /api/v1/orders/**        → order-service       (8085)
 *   /api/v1/payments/**      → payment-service     (8086)
 *   /api/v1/delivery/**      → delivery-service    (8087)
 *   /api/v1/reviews/**       → review-service      (8088)
 *   /api/v1/notifications/** → notification-service(8089)
 *   /docs/{service}/**       → Swagger UI per service
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}