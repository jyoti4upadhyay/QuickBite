package com.quickbite.apigateway.fallback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fallback controller — called by Resilience4j circuit breakers
 * when a downstream service is unavailable or too slow.
 *
 * All fallback URIs in application.yml point to this controller.
 * Returns a structured JSON body instead of an ugly 503 page.
 */
@RestController
@RequestMapping("/fallback")
@Slf4j
public class FallbackController {

    /**
     * Generic fallback for all services.
     * Route: forward:/fallback/service-unavailable
     */
    @GetMapping("/service-unavailable")
    public Mono<ResponseEntity<Map<String, Object>>> serviceUnavailable(
            ServerWebExchange exchange) {

        String path = getOriginalPath(exchange);
        log.warn("Circuit breaker triggered for path: {}", path);

        return Mono.just(ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(buildResponse(
                        "Service temporarily unavailable",
                        "The requested service is down or overloaded. Please retry in a few seconds.",
                        path
                )));
    }

    /**
     * Specific fallback for auth-service.
     * Route: forward:/fallback/auth-unavailable
     */
    @GetMapping("/auth-unavailable")
    public Mono<ResponseEntity<Map<String, Object>>> authUnavailable(
            ServerWebExchange exchange) {

        String path = getOriginalPath(exchange);
        log.warn("Auth service circuit breaker triggered for path: {}", path);

        return Mono.just(ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(buildResponse(
                        "Authentication service unavailable",
                        "Login and registration are temporarily unavailable. Please try again shortly.",
                        path
                )));
    }

    /**
     * Generic fallback for gateway-level errors (e.g. no route matched).
     */
    @GetMapping("/gateway-error")
    public Mono<ResponseEntity<Map<String, Object>>> gatewayError(
            ServerWebExchange exchange) {

        return Mono.just(ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(buildResponse(
                        "Gateway error",
                        "The gateway encountered an unexpected error.",
                        getOriginalPath(exchange)
                )));
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Map<String, Object> buildResponse(String message, String details, String path) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success",   false);
        body.put("message",   message);
        body.put("details",   details);
        body.put("path",      path);
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("retryAfter", "30 seconds");
        return body;
    }

    private String getOriginalPath(ServerWebExchange exchange) {
        // Spring Gateway stores the original path before forwarding
        Object originalPath = exchange.getAttributes()
                .get("org.springframework.cloud.gateway.support.ServerWebExchangeUtils.gatewayOriginalRequestUrl");
        return originalPath != null ? originalPath.toString() : "unknown";
    }
}
