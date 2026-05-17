package com.quickbite.notification.config;

import com.quickbite.notification.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s ->
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/actuator/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/v3/api-docs"
                        ).permitAll()

                        .requestMatchers(
                                "/api/v1/notifications/send",
                                "/api/v1/notifications/broadcast",
                                "/api/v1/notifications/order",
                                "/api/v1/notifications/payment",
                                "/api/v1/notifications",
                                "/api/v1/notifications/admin/**"
                        ).hasRole("ADMIN")

                        .requestMatchers("/api/v1/notifications/user/**")
                        .hasAnyRole("CUSTOMER", "RESTAURANT_OWNER", "DELIVERY_AGENT", "ADMIN")

                        .requestMatchers(
                                "/api/v1/notifications/*/read",
                                "/api/v1/notifications/read-all",
                                "/api/v1/notifications/unread-count",
                                "/api/v1/notifications/*"
                        ).hasAnyRole("CUSTOMER", "RESTAURANT_OWNER", "DELIVERY_AGENT", "ADMIN")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}