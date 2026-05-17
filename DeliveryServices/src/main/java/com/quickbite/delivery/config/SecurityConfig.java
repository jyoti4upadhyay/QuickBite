package com.quickbite.delivery.config;

import com.quickbite.delivery.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sm ->
                        sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/v3/api-docs",
                                "/actuator/**",
                                "/ws/**"
                        ).permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/v1/delivery/agents/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/delivery/agents/user/**").permitAll()

                        .requestMatchers("/api/v1/delivery/analytics/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/delivery/agents/pending-verification").hasRole("ADMIN")
                        .requestMatchers("/api/v1/delivery/agents/*/verify").hasRole("ADMIN")
                        .requestMatchers("/api/v1/delivery/agents/*/deactivate").hasRole("ADMIN")
                        .requestMatchers("/api/v1/delivery/agents/*/assign").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/delivery/agents").hasRole("ADMIN")

                        .requestMatchers("/api/v1/delivery/**")
                        .hasAnyRole("DELIVERY_AGENT", "ADMIN", "RESTAURANT_OWNER", "CUSTOMER")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}