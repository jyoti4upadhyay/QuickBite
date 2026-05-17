package com.quickbite.apigateway.config;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

/**
 * Centralised whitelist of public endpoints that bypass JWT authentication.
 *
 * Any path NOT on this list will require a valid Bearer token.
 * Patterns support exact strings and prefix-wildcards (ends with /**).
 */
@Component
public class RouteValidator {

    /**
     * Endpoints reachable without a JWT token.
     * Add new public paths here — no other file needs to change.
     */
    public static final List<String> PUBLIC_ENDPOINTS = List.of(

        // ── Auth ──────────────────────────────────────────────────────────────
        "/api/v1/auth/register",
        "/api/v1/auth/login",
        "/api/v1/auth/refresh",
        "/api/v1/auth/validate-token",
        "/api/v1/auth/oauth2/providers",

        // ── OAuth2 browser-driven flow ────────────────────────────────────────
        "/oauth2/",
        "/login/oauth2/",

        // ── Restaurant – read only ────────────────────────────────────────────
        // Handled per-route (GET only), not here — the filter
        // checks HTTP method separately for restaurant/menu/review reads.

        // ── Swagger / API Docs ────────────────────────────────────────────────
        "/docs/",
        "/v3/api-docs",
        "/swagger-ui",
        "/actuator/health",
        "/actuator/info",

        // ── Gateway health ────────────────────────────────────────────────────
        "/fallback/"
    );

    /**
     * Predicate that returns TRUE when the request is PUBLIC (no JWT needed).
     *
     * Logic:
     *   - Exact match with any PUBLIC_ENDPOINTS entry, OR
     *   - Request path starts with a whitelisted prefix (prefix/** entries)
     */
    public Predicate<ServerHttpRequest> isPublic() {
        return request -> PUBLIC_ENDPOINTS.stream()
                .anyMatch(uri -> request.getURI().getPath().startsWith(uri));
    }

    /**
     * Returns TRUE when the request REQUIRES authentication (inverse of above).
     */
    public Predicate<ServerHttpRequest> isSecured() {
        return isPublic().negate();
    }
}
