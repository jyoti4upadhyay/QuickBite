package com.quickbite.auth.controller;

import com.quickbite.auth.dto.request.*;
import com.quickbite.auth.dto.response.ApiResponse;
import com.quickbite.auth.dto.response.AuthResponse;
import com.quickbite.auth.dto.response.UserResponse;
import com.quickbite.auth.entity.User;
import com.quickbite.auth.service.AuthService;
import com.quickbite.auth.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for Auth / User management.
 *
 * Base path: /api/v1/auth
 *
 * Public endpoints (no JWT):
 *   POST /register
 *   POST /login
 *   POST /refresh
 *
 * Authenticated endpoints (any role):
 *   GET  /profile
 *   PUT  /profile
 *   PUT  /password
 *   POST /logout
 *   DELETE /account
 *
 * Admin-only endpoints:
 *   GET  /admin/users
 *   GET  /admin/users/{id}
 *   GET  /admin/users/role/{role}
 *   PUT  /admin/users/{id}/reactivate
 *   POST /validate-token   (internal use – other services call this)
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

    // ── Public ────────────────────────────────────────────────────────────────

    /**
     * Register a new user (CUSTOMER, RESTAURANT_OWNER, or DELIVERY_AGENT).
     * ADMIN accounts are created by other admins only.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        log.info("Register request for email: {}", request.getEmail());
        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", response));
    }

    /**
     * Login with email + password.
     * Returns access token (short-lived) + refresh token (long-lived).
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        log.info("Login request for email: {}", request.getEmail());
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * Rotate tokens using a valid refresh token.
     * Issues a new access token + new refresh token (old refresh revoked).
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse response = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }

    // ── Authenticated (any role) ──────────────────────────────────────────────

    /**
     * Get the currently authenticated user's profile.
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        UserResponse user = authService.getUserByEmail(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", user));
    }

    /**
     * Update mutable profile fields (fullName, phone, profilePicUrl).
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequest request) {

        UserResponse user = authService.updateProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", user));
    }

    /**
     * Change password (requires current password for verification).
     * Invalidates all existing refresh tokens.
     */
    @PutMapping("/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request) {

        authService.changePassword(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully"));
    }

    /**
     * Logout – revokes all refresh tokens for the authenticated user.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @AuthenticationPrincipal UserDetails userDetails) {

        authService.logout(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }

    /**
     * Soft-delete the authenticated user's account.
     * Revokes all tokens. Cannot be undone by the user themselves.
     */
    @DeleteMapping("/account")
    public ResponseEntity<ApiResponse<Void>> deactivateAccount(
            @AuthenticationPrincipal UserDetails userDetails) {

        authService.deactivateAccount(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Account deactivated"));
    }

    // ── Internal (service-to-service) ─────────────────────────────────────────

    /**
     * Other microservices call this endpoint to validate a JWT and get the email.
     * Protected so only authenticated internal calls can use it.
     *
     * In production, this is often replaced by a shared JWT library, but
     * keeping it as an endpoint allows for token-blacklist checks.
     */
    @PostMapping("/validate-token")
    public ResponseEntity<ApiResponse<String>> validateToken(
            @RequestHeader("X-Auth-Token") String token) {

        String email = authService.validateTokenAndGetEmail(token);
        return ResponseEntity.ok(ApiResponse.success("Token is valid", email));
    }

    // ── Admin only ────────────────────────────────────────────────────────────

    @GetMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("User found",
                authService.getUserById(id)));
    }

    @GetMapping("/admin/users/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsersByRole(
            @PathVariable User.Role role) {

        return ResponseEntity.ok(ApiResponse.success("Users retrieved",
                authService.getUsersByRole(role)));
    }

    @PutMapping("/admin/users/{id}/reactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> reactivateAccount(
            @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success("Account reactivated",
                authService.reactivateAccount(id)));
    }
    @PostMapping("/register/send-otp")
    public ResponseEntity<ApiResponse<Void>> sendRegisterOtp(
            @Valid @RequestBody EmailOtpRequest request) {

        otpService.sendRegisterOtp(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success("OTP sent to email"));
    }

    @PostMapping("/register/verify-otp")
    public ResponseEntity<ApiResponse<Void>> verifyRegisterOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        otpService.verifyRegisterOtp(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(ApiResponse.success("Email verified"));
    }

    @PostMapping("/forgot-password/send-otp")
    public ResponseEntity<ApiResponse<Void>> sendForgotPasswordOtp(
            @Valid @RequestBody EmailOtpRequest request) {

        otpService.sendForgotPasswordOtp(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success("Password reset OTP sent"));
    }

    @PostMapping("/forgot-password/reset")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        otpService.resetPassword(
                request.getEmail(),
                request.getOtp(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(ApiResponse.success("Password reset successful"));
    }

}