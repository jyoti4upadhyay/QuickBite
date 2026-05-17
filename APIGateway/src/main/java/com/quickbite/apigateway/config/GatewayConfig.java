package com.quickbite.apigateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

/**
 * Spring beans referenced in application.yml (#{@beanName} SpEL).
 */
@Configuration
public class GatewayConfig {

    /**
     * Rate limiter key: client IP address.
     *
     * In production behind a reverse proxy, replace with:
     *   request.getHeaders().getFirst("X-Forwarded-For")
     * to get the real client IP.
     *
     * Alternative key resolvers you could swap in:
     *   - userKeyResolver  → rate limit per authenticated user (email from JWT)
     *   - apiKeyResolver   → rate limit per API key header
     */
    @Bean
    @Primary
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String ip = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
            return Mono.just(ip);
        };
    }

    /**
     * User-based rate limiter key — used for authenticated routes.
     * Falls back to IP if no X-User-Email header is present.
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userEmail = exchange.getRequest().getHeaders().getFirst("X-User-Email");
            if (userEmail != null && !userEmail.isBlank()) {
                return Mono.just(userEmail);
            }
            String ip = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
            return Mono.just(ip);
        };
    }
}
