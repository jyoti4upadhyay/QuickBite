package com.quickbite.auth.controller;

import com.quickbite.auth.dto.request.LoginRequest;
import com.quickbite.auth.dto.request.RefreshTokenRequest;
import com.quickbite.auth.dto.request.RegisterRequest;
import com.quickbite.auth.dto.response.ApiResponse;
import com.quickbite.auth.dto.response.AuthResponse;
import com.quickbite.auth.entity.User;
import com.quickbite.auth.service.AuthService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void shouldRegisterUser() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Jyoti");
        request.setEmail("jyoti@gmail.com");
        request.setPassword("123456");
        request.setPhone("9999999999");
        request.setRole(User.Role.CUSTOMER);

        AuthResponse authResponse = mock(AuthResponse.class);

        when(authService.register(request)).thenReturn(authResponse);

        ResponseEntity<ApiResponse<AuthResponse>> response =
                authController.register(request);

        assertEquals(201, response.getStatusCode().value());
        verify(authService, times(1)).register(request);
    }

    @Test
    void shouldLoginUser() {
        LoginRequest request = new LoginRequest();
        request.setEmail("jyoti@gmail.com");
        request.setPassword("123456");

        AuthResponse authResponse = mock(AuthResponse.class);

        when(authService.login(request)).thenReturn(authResponse);

        ResponseEntity<ApiResponse<AuthResponse>> response =
                authController.login(request);

        assertEquals(200, response.getStatusCode().value());
        verify(authService, times(1)).login(request);
    }

    @Test
    void shouldRefreshToken() {
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("refresh-token");

        AuthResponse authResponse = mock(AuthResponse.class);

        when(authService.refreshToken("refresh-token")).thenReturn(authResponse);

        ResponseEntity<ApiResponse<AuthResponse>> response =
                authController.refreshToken(request);

        assertEquals(200, response.getStatusCode().value());
        verify(authService, times(1)).refreshToken("refresh-token");
    }
}