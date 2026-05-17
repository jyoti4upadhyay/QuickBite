package com.quickbite.restaurant.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth

                        // Swagger
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/v3/api-docs"
                        ).permitAll()

                        // Actuator
                        .requestMatchers("/actuator/**").permitAll()

                        // Public GET APIs
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurants").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/search").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/nearby").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/cuisine/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurants/{id}").permitAll()

                        // Internal
                        .requestMatchers("/api/v1/restaurants/internal/**").permitAll()

                        // Owner APIs
                        .requestMatchers(HttpMethod.POST, "/api/v1/restaurants")
                        .hasAnyRole("RESTAURANT_OWNER", "ADMIN")

                        .requestMatchers("/api/v1/restaurants/owner/**")
                        .hasRole("RESTAURANT_OWNER")

                        .requestMatchers(HttpMethod.PUT, "/api/v1/restaurants/*")
                        .hasRole("RESTAURANT_OWNER")

                        .requestMatchers(HttpMethod.DELETE, "/api/v1/restaurants/*")
                        .hasRole("RESTAURANT_OWNER")

                        .requestMatchers(HttpMethod.PUT, "/api/v1/restaurants/*/toggle-open")
                        .hasRole("RESTAURANT_OWNER")

                        .requestMatchers(HttpMethod.PUT, "/api/v1/restaurants/*/operating-hours")
                        .hasRole("RESTAURANT_OWNER")

                        // Admin APIs
                        .requestMatchers("/api/v1/restaurants/admin/**")
                        .hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Component
    @Slf4j
    public static class JwtAuthFilter extends OncePerRequestFilter {

        @Value("${jwt.secret}")
        private String jwtSecret;

        @Override
        protected void doFilterInternal(
                @NonNull HttpServletRequest request,
                @NonNull HttpServletResponse response,
                @NonNull FilterChain chain
        ) throws ServletException, IOException {

            String header = request.getHeader("Authorization");

            if (!StringUtils.hasText(header) || !header.startsWith("Bearer ")) {
                chain.doFilter(request, response);
                return;
            }

            try {
                String token = header.substring(7);

                SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

                Claims claims = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                String email = claims.getSubject();
                String role = claims.get("role", String.class);
                Long userId = claims.get("userId", Long.class);

                if (StringUtils.hasText(email)
                        && StringUtils.hasText(role)
                        && SecurityContextHolder.getContext().getAuthentication() == null) {

                    String finalRole = role.startsWith("ROLE_") ? role : "ROLE_" + role;

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    List.of(new SimpleGrantedAuthority(finalRole))
                            );

                    SecurityContextHolder.getContext().setAuthentication(auth);

                    request.setAttribute("userId", userId);
                    request.setAttribute("email", email);
                    request.setAttribute("role", role);
                }

            } catch (Exception e) {
                log.warn("JWT validation failed for {}: {}", request.getRequestURI(), e.getMessage());
            }

            chain.doFilter(request, response);
        }
    }
}