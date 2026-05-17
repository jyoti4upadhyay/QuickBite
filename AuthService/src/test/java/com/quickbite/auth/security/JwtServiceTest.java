package com.quickbite.auth.security;

import com.quickbite.auth.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    @Test
    @DisplayName("Should generate access token")
    void shouldGenerateAccessToken() {
        JwtService jwtService = new JwtService();

        ReflectionTestUtils.setField(
                jwtService,
                "jwtSecret",
                "quickbite-super-secret-jwt-key-must-be-at-least-256-bits-long-for-hs256-algorithm"
        );

        ReflectionTestUtils.setField(
                jwtService,
                "accessTokenExpiryMs",
                900000L
        );

        User user = User.builder()
                .id(1L)
                .fullName("Jyoti Upadhyay")
                .email("jyoti@gmail.com")
                .role(User.Role.CUSTOMER)
                .isActive(true)
                .isLocked(false)
                .build();

        String token = jwtService.generateAccessToken(user);

        assertThat(token).isNotBlank();
    }

    @Test
    @DisplayName("Should extract email from token")
    void shouldExtractEmailFromToken() {
        JwtService jwtService = new JwtService();

        ReflectionTestUtils.setField(
                jwtService,
                "jwtSecret",
                "quickbite-super-secret-jwt-key-must-be-at-least-256-bits-long-for-hs256-algorithm"
        );

        ReflectionTestUtils.setField(
                jwtService,
                "accessTokenExpiryMs",
                900000L
        );

        User user = User.builder()
                .id(1L)
                .fullName("Jyoti Upadhyay")
                .email("jyoti@gmail.com")
                .role(User.Role.CUSTOMER)
                .isActive(true)
                .isLocked(false)
                .build();

        String token = jwtService.generateAccessToken(user);
        String email = jwtService.extractEmail(token);

        assertThat(email).isEqualTo("jyoti@gmail.com");
    }
}