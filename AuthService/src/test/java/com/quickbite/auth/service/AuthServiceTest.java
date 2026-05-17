package com.quickbite.auth.service;

import com.quickbite.auth.dto.request.LoginRequest;
import com.quickbite.auth.dto.request.RegisterRequest;
import com.quickbite.auth.entity.User;
import com.quickbite.auth.exception.InvalidCredentialsException;
import com.quickbite.auth.repository.RefreshTokenRepository;
import com.quickbite.auth.repository.UserRepository;
import com.quickbite.auth.security.JwtService;
import com.quickbite.auth.service.impl.AuthServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {

        ReflectionTestUtils.setField(
                authService,
                "refreshTokenExpiryDays",
                7
        );
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        RegisterRequest request = new RegisterRequest();

        request.setFullName("Jyoti");
        request.setEmail("jyoti@gmail.com");
        request.setPassword("123456");
        request.setPhone("9999999999");
        request.setRole(User.Role.CUSTOMER);

        when(userRepository.existsByEmail("jyoti@gmail.com"))
                .thenReturn(true);

        assertThrows(RuntimeException.class,
                () -> authService.register(request));

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenLoginEmailNotFound() {

        LoginRequest request = new LoginRequest();

        request.setEmail("wrong@gmail.com");
        request.setPassword("123456");

        when(userRepository.findByEmail("wrong@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(request));
    }
}