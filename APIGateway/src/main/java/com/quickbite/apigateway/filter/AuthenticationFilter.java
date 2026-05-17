package com.quickbite.apigateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickbite.apigateway.config.JwtUtil;
import com.quickbite.apigateway.config.RouteValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JWT Authentication Gateway Filter.
 *
 * Applied per-route in application.yml: - AuthenticationFilter
 *
 * What it does:
 *  1. Skip if route is in the public whitelist.
 *  2. Reject if Authorization header is missing.
 *  3. Validate JWT signature + expiry via JwtUtil.
 *  4. Extract claims and forward them as internal headers to downstream services:
 *       X-User-Email   → user's email
 *       X-User-Id      → user's DB id
 *       X-User-Role    → user's role (CUSTOMER, ADMIN, …)
 *       X-Auth-Provider→ LOCAL | GOOGLE | GITHUB
 *       X-Request-Id   → unique request trace ID
 *  5. Strip the original Authorization header from the downstream request
 *     so downstream services don't re-validate the token (optional, uncomment).
 */
@Component
@Slf4j
public class AuthenticationFilter
        extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final RouteValidator routeValidator;
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public AuthenticationFilter(RouteValidator routeValidator,
                                JwtUtil jwtUtil,
                                ObjectMapper objectMapper) {
        super(Config.class);
        this.routeValidator = routeValidator;
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {

            ServerHttpRequest request = exchange.getRequest();
            String requestId = UUID.randomUUID().toString().substring(0, 8);

            log.debug("[{}] Incoming: {} {}", requestId,
                    request.getMethod(), request.getURI().getPath());

            // ── 1. Skip authentication for public routes ──────────────────────
            if (routeValidator.isPublic().test(request)) {
                log.debug("[{}] Public route – skipping JWT check", requestId);
                return chain.filter(addRequestId(exchange, requestId));
            }

            // ── 2. Check Authorization header ─────────────────────────────────
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("[{}] Missing or malformed Authorization header for path: {}",
                        requestId, request.getURI().getPath());
                return unauthorizedResponse(exchange,
                        "Authorization header missing. Expected: 'Bearer <token>'");
            }

            String token = authHeader.substring(7);

            // ── 3. Validate JWT ───────────────────────────────────────────────
            if (!jwtUtil.isTokenValid(token)) {
                log.warn("[{}] Invalid or expired JWT for path: {}",
                        requestId, request.getURI().getPath());
                return unauthorizedResponse(exchange,
                        "JWT token is invalid or has expired. Please login again.");
            }

            // ── 4. Extract claims ─────────────────────────────────────────────
            String email    = jwtUtil.extractEmail(token);
            String role     = jwtUtil.extractRole(token);
            Long   userId   = jwtUtil.extractUserId(token);
            String provider = jwtUtil.extractProvider(token);

            log.debug("[{}] Authenticated: email={}, role={}, userId={}",
                    requestId, email, role, userId);

            // ── 5. Mutate request: add internal headers, propagate downstream ─
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Email",    email   != null ? email   : "")
                    .header("X-User-Id",       userId  != null ? userId.toString() : "")
                    .header("X-User-Role",     role    != null ? role    : "")
                    .header("X-Auth-Provider", provider != null ? provider : "LOCAL")
                    .header("X-Request-Id",    requestId)
                    // Remove Authorization so downstream services
                    // don't double-validate (they trust the internal headers).
                    // Uncomment the next line if downstream services don't need the raw token:
                    // .headers(h -> h.remove(HttpHeaders.AUTHORIZATION))
                    .build();

            ServerWebExchange mutatedExchange = exchange.mutate()
                    .request(mutatedRequest)
                    .build();

            return chain.filter(mutatedExchange);
        };
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Adds X-Request-Id to public route requests for tracing. */
    private ServerWebExchange addRequestId(ServerWebExchange exchange, String requestId) {
        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .header("X-Request-Id", requestId)
                .build();
        return exchange.mutate().request(mutated).build();
    }

    /** Returns a 401 JSON response without forwarding to any downstream service. */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success",   false);
        body.put("message",   message);
        body.put("status",    HttpStatus.UNAUTHORIZED.value());
        body.put("timestamp", LocalDateTime.now().toString());

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            bytes = ("{\"success\":false,\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        }

        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    /** Config class — add filter-level configuration here if needed in future. */
    public static class Config {
        // e.g. required roles, custom claims — extensible
    }
}
