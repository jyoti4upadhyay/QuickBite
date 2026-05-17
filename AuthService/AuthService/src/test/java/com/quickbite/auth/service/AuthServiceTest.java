package com.quickbite.auth.service;

import com.quickbite.auth.dto.request.LoginRequest;
import com.quickbite.auth.dto.request.RegisterRequest;
import com.quickbite.auth.dto.response.AuthResponse;
import com.quickbite.auth.entity.RefreshToken;
import com.quickbite.auth.entity.User;
import com.quickbite.auth.repository.RefreshTokenRepository;
import com.quickbite.auth.repository.UserRepository;
import com.quickbite.auth.security.JwtService;
import com.quickbite.auth.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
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

    @Test
    void registerUserTest() throws Exception {
        setField("refreshTokenExpiryDays", 7);

        RegisterRequest request = RegisterRequest.builder()
                .fullName("Jyoti Upadhyay")
                .email("jyoti@gmail.com")
                .password("Jyoti@123")
                .phone("9876543210")
                .role(User.Role.CUSTOMER)
                .build();

        User savedUser = User.builder()
                .id(1L)
                .fullName("Jyoti Upadhyay")
                .email("jyoti@gmail.com")
                .passwordHash("encodedPassword")
                .phone("9876543210")
                .role(User.Role.CUSTOMER)
                .provider(User.AuthProvider.LOCAL)
                .isActive(true)
                .isLocked(false)
                .failedLoginAttempts(0)
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateAccessToken(savedUser)).thenReturn("access-token");
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse result = authService.register(request);

        assertNotNull(result);
        assertEquals("access-token", result.getAccessToken());
        assertEquals("jyoti@gmail.com", result.getUser().getEmail());

        verify(userRepository, times(1)).save(any(User.class));
        verify(refreshTokenRepository, times(1)).save(any(RefreshToken.class));
    }

    private void setField(String fieldName, Object value) throws Exception {
        Field field = AuthServiceImpl.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(authService, value);
    }
}