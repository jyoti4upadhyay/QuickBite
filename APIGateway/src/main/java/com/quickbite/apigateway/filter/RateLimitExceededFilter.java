package com.quickbite.apigateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Intercepts 429 Too Many Requests responses from the RequestRateLimiter filter
 * and replaces Spring's default (empty) body with a descriptive JSON message.
 */
@Component
@Slf4j
public class RateLimitExceededFilter implements GlobalFilter, Ordered {

    private static final String RATE_LIMIT_BODY = """
            {
              "success": false,
              "message": "Too many requests. You are being rate limited.",
              "details": "Please wait a moment before retrying. Limit: 50 requests/second.",
              "status": 429,
              "timestamp": "%s"
            }
            """;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return chain.filter(exchange).then(Mono.defer(() -> {
            if (exchange.getResponse().getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {

                log.warn("Rate limit exceeded for IP: {}  Path: {}",
                        exchange.getRequest().getRemoteAddress() != null
                                ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                                : "unknown",
                        exchange.getRequest().getURI().getPath());

                // Only replace if the response hasn't been committed (body not yet written)
                if (!exchange.getResponse().isCommitted()) {
                    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                    exchange.getResponse().getHeaders().add("Retry-After", "1");

                    String body = RATE_LIMIT_BODY.formatted(LocalDateTime.now().toString());
                    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                    DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
                    return exchange.getResponse().writeWith(Mono.just(buffer));
                }
            }
            return Mono.empty();
        }));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 2;
    }
}
