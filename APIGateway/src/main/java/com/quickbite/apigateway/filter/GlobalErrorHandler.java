package com.quickbite.apigateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gateway-level exception handler.
 *
 * Spring Cloud Gateway throws exceptions for:
 *   - No route found           → 404
 *   - Service unavailable      → 503
 *   - Connection refused       → 503
 *   - Timeout                  → 504
 *
 * Without this handler, you'd get Spring's default Whitelabel error page.
 * This converts all gateway errors into consistent JSON bodies.
 *
 * Order(-1) ensures this runs before Spring's DefaultErrorWebExceptionHandler.
 */
@Component
@Order(-1)
@RequiredArgsConstructor
@Slf4j
public class GlobalErrorHandler implements ErrorWebExceptionHandler {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {

        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        HttpStatus status;
        String message;

        if (ex instanceof NotFoundException) {
            status  = HttpStatus.NOT_FOUND;
            message = "No route found for: " + exchange.getRequest().getURI().getPath();
            log.warn("Route not found: {}", exchange.getRequest().getURI().getPath());

        } else if (ex instanceof ResponseStatusException rse) {
            status  = HttpStatus.valueOf(rse.getStatusCode().value());
            message = rse.getReason() != null ? rse.getReason() : rse.getMessage();
            log.warn("ResponseStatusException: {} - {}", status, message);

        } else if (ex instanceof java.net.ConnectException
                || ex instanceof io.netty.channel.ConnectTimeoutException) {
            status  = HttpStatus.SERVICE_UNAVAILABLE;
            message = "Cannot connect to downstream service. It may be down or unreachable.";
            log.error("Downstream connection failed: {}", ex.getMessage());

        } else if (ex instanceof java.util.concurrent.TimeoutException) {
            status  = HttpStatus.GATEWAY_TIMEOUT;
            message = "Downstream service did not respond in time.";
            log.error("Gateway timeout: {}", ex.getMessage());

        } else {
            status  = HttpStatus.INTERNAL_SERVER_ERROR;
            message = "An unexpected gateway error occurred.";
            log.error("Unexpected gateway error", ex);
        }

        response.setStatusCode(status);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success",   false);
        body.put("message",   message);
        body.put("status",    status.value());
        body.put("path",      exchange.getRequest().getURI().getPath());
        body.put("timestamp", LocalDateTime.now().toString());

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            bytes = ("{\"success\":false,\"message\":\"" + message + "\"}")
                    .getBytes(StandardCharsets.UTF_8);
        }

        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}
