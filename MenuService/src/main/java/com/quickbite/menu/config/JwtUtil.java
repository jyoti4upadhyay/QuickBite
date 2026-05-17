package com.quickbite.menu.config;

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

    // ✅ FIX: use UTF-8 (important for consistent key)
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // ✅ Extract all claims safely
    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // ✅ FIX: support ALL possible role formats
    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);

        // 1. role (most common)
        String role = claims.get("role", String.class);
        if (role != null) {
            return role.replace("ROLE_", "");
        }

        // 2. roles array
        Object roles = claims.get("roles");
        if (roles instanceof List<?> list && !list.isEmpty()) {
            return list.get(0).toString().replace("ROLE_", "");
        }

        // 3. authorities array (Spring Security format)
        Object authorities = claims.get("authorities");
        if (authorities instanceof List<?> list && !list.isEmpty()) {
            return list.get(0).toString().replace("ROLE_", "");
        }

        log.warn("No role found in JWT");
        return null;
    }

    // ✅ Extract email (important for debugging)
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // ✅ Validate token
    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);

            return claims.getExpiration() != null &&
                    claims.getExpiration().after(new Date());

        } catch (Exception e) {
            log.warn("JWT validation failed: {}", e.getMessage());
            return false;
        }
    }
}