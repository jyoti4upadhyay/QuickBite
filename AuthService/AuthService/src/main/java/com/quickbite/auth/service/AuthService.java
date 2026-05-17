package com.quickbite.auth.service;

import com.quickbite.auth.dto.request.*;
import com.quickbite.auth.dto.response.AuthResponse;
import com.quickbite.auth.dto.response.UserResponse;
import com.quickbite.auth.entity.User;

import java.util.List;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(String refreshToken);

    UserResponse getUserByEmail(String email);

    UserResponse getUserById(Long id);

    List<UserResponse> getUsersByRole(User.Role role);

    UserResponse updateProfile(String email, UpdateProfileRequest request);

    void changePassword(String email, ChangePasswordRequest request);

    void logout(String email);

    void deactivateAccount(String email);

    UserResponse reactivateAccount(Long id);

    String validateTokenAndGetEmail(String token);

    List<UserResponse> getAllUsers();
}