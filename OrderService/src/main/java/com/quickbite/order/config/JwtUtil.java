package com.quickbite.order.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class JwtUtil {

    @Value("${jwt.secret:quickbite-super-secret-jwt-key-must-be-at-least-256-bits-long-for-hs256-algorithm}")
    private String secret;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Long extractUserId(String token) {
        Object userId = extractAllClaims(token).get("userId");

        if (userId instanceof Long id) return id;
        if (userId instanceof Integer id) return id.longValue();
        if (userId != null) return Long.valueOf(userId.toString());

        return null;
    }

    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);

        String role = claims.get("role", String.class);
        if (role != null) return role.replace("ROLE_", "");

        Object roles = claims.get("roles");
        if (roles instanceof List<?> list && !list.isEmpty()) {
            return list.get(0).toString().replace("ROLE_", "");
        }

        Object authorities = claims.get("authorities");
        if (authorities instanceof List<?> list && !list.isEmpty()) {
            return list.get(0).toString().replace("ROLE_", "");
        }

        log.warn("No role found in JWT");
        return null;
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getExpiration() != null
                    && claims.getExpiration().after(new Date());
        } catch (Exception e) {
            log.warn("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }
}