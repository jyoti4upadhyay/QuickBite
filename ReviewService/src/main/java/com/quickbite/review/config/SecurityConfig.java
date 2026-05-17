package com.quickbite.review.config;

import com.quickbite.review.filter.JwtAuthenticationFilter;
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

                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/v3/api-docs"
                        ).permitAll()

                        .requestMatchers("/actuator/**").permitAll()

                        // public read APIs
                        .requestMatchers(HttpMethod.GET, "/api/v1/reviews/{reviewId}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/reviews/order/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/reviews/restaurant/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/reviews/agent/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/reviews/stats/**").permitAll()

                        // admin-only
                        .requestMatchers(HttpMethod.GET, "/api/v1/reviews").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/reviews/flagged").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/reviews/*/moderate").hasRole("ADMIN")

                        // customer review actions
                        .requestMatchers(HttpMethod.POST, "/api/v1/reviews").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/reviews/*").hasAnyRole("CUSTOMER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/reviews/*").hasAnyRole("CUSTOMER", "ADMIN")

                        // restaurant owner/admin moderation flag
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/reviews/*/flag")
                        .hasAnyRole("RESTAURANT_OWNER", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/v1/reviews/customer/**")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}