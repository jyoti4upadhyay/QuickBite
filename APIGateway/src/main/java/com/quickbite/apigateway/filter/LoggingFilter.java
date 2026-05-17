package com.quickbite.apigateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Global filter — runs on EVERY request through the gateway.
 *
 * Responsibilities:
 *   - Logs incoming request: method, path, client IP, User-Agent
 *   - Logs outgoing response: status code, duration in ms
 *   - Adds X-Response-Time header for the client (useful for debugging)
 *
 * Ordered.HIGHEST_PRECEDENCE - 1 ensures this runs just after Spring's
 * own first filter so we capture as much of the request lifecycle as possible.
 */
@Component
@Slf4j
public class LoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request  = exchange.getRequest();
        long startTime = System.currentTimeMillis();

        String clientIp = request.getRemoteAddress() != null
                ? request.getRemoteAddress().getAddress().getHostAddress()
                : "unknown";

        String requestId = request.getHeaders().getFirst("X-Request-Id");

        log.info("→ REQUEST  [{}] {} {} | IP: {} | UA: {}",
                requestId != null ? requestId : "-",
                request.getMethod(),
                request.getURI().getPath(),
                clientIp,
                request.getHeaders().getFirst("User-Agent") != null
                        ? truncate(request.getHeaders().getFirst("User-Agent"), 60)
                        : "-"
        );

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {

            ServerHttpResponse response = exchange.getResponse();
            long duration = System.currentTimeMillis() - startTime;

            // Add response time header so the frontend/load tester can see it
            response.getHeaders().add("X-Response-Time", duration + "ms");

            log.info("← RESPONSE [{}] {} {} | Status: {} | Duration: {}ms",
                    requestId != null ? requestId : "-",
                    request.getMethod(),
                    request.getURI().getPath(),
                    response.getStatusCode() != null ? response.getStatusCode().value() : "?",
                    duration
            );
        }));
    }

    @Override
    public int getOrder() {
        // Run just before the first route-specific filter
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }

    private String truncate(String s, int maxLen) {
        return s != null && s.length() > maxLen ? s.substring(0, maxLen) + "…" : s;
    }
}
