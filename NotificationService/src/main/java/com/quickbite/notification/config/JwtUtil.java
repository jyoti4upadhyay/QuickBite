package com.quickbite.notification.config;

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

    @Value("${jwt.secret}")
    private String secret;

    // 🔑 Generate signing key
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // ✅ FIXED: Proper JWT parsing (NOT builder)
    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // 📧 Extract email (subject)
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // 🆔 Extract userId safely
    public Long extractUserId(String token) {
        Object userId = extractAllClaims(token).get("userId");

        if (userId instanceof Long id) return id;
        if (userId instanceof Integer id) return id.longValue();
        if (userId != null) return Long.valueOf(userId.toString());

        return null;
    }

    // 👤 Extract role (handles multiple formats)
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

    // 🔐 Validate token
    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getExpiration() != null &&
                    claims.getExpiration().after(new Date());
        } catch (Exception e) {
            log.warn("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }
}