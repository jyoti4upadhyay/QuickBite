package com.quickbite.auth.service.impl;

import com.quickbite.auth.dto.request.*;
import com.quickbite.auth.dto.response.AuthResponse;
import com.quickbite.auth.dto.response.UserResponse;
import com.quickbite.auth.entity.RefreshToken;
import com.quickbite.auth.entity.User;
import com.quickbite.auth.exception.*;
import com.quickbite.auth.repository.RefreshTokenRepository;
import com.quickbite.auth.repository.UserRepository;
import com.quickbite.auth.security.JwtService;
import com.quickbite.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.refresh-token-expiry-days:7}")
    private int refreshTokenExpiryDays;

    @Value("${app.security.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.security.lock-duration-minutes:30}")
    private int lockDurationMinutes;

    // ─── Register ─────────────────────────────────────────────────────────────

    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering user: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(request.getRole())
                .provider(User.AuthProvider.LOCAL)
                .isActive(true)
                .isLocked(false)
                .failedLoginAttempts(0)
                .build();

        User saved = userRepository.save(user);
        log.info("User registered: {} (role={})", saved.getEmail(), saved.getRole());

        String accessToken = jwtService.generateAccessToken(saved);
        String rawRefreshToken = createRefreshToken(saved, null);

        return buildAuthResponse(accessToken, rawRefreshToken, saved);
    }

    // ─── Login ────────────────────────────────────────────────────────────────

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!user.getIsActive()) {
            throw new AccountDeactivatedException("Account is deactivated. Contact support.");
        }

        if (user.isAccountLocked()) {
            throw new AccountLockedException(
                    "Account is locked until " + user.getLockExpiresAt() + ". Try again later.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            handleFailedLogin(user);
            throw new InvalidCredentialsException("Invalid email or password");
        }

        // Successful login
        user.resetFailedAttempts();
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        String accessToken  = jwtService.generateAccessToken(user);
        String rawRefresh   = createRefreshToken(user, null);

        log.info("Login successful: {}", user.getEmail());
        return buildAuthResponse(accessToken, rawRefresh, user);
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    @Override
    public AuthResponse refreshToken(String rawRefreshToken) {
        RefreshToken stored = refreshTokenRepository.findByToken(rawRefreshToken)
                .orElseThrow(() -> new InvalidTokenException("Refresh token not found"));

        if (!stored.isValid()) {
            throw new TokenExpiredException("Refresh token has expired or been revoked. Please login again.");
        }

        User user = stored.getUser();

        // Rotate: revoke old token and issue a new one
        stored.setIsRevoked(true);
        refreshTokenRepository.save(stored);

        String newAccessToken  = jwtService.generateAccessToken(user);
        String newRawRefresh   = createRefreshToken(user, stored.getDeviceInfo());

        return buildAuthResponse(newAccessToken, newRawRefresh, user);
    }

    // ─── Profile ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        return mapToResponse(findUserByEmail(email));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapToResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = findUserByEmail(email);

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getProfilePicUrl() != null) {
            user.setProfilePicUrl(request.getProfilePicUrl());
        }

        return mapToResponse(userRepository.save(user));
    }

    @Override
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = findUserByEmail(email);

        if (user.isOAuthUser()) {
            throw new AuthException("OAuth2 users cannot change password via this endpoint", HttpStatus.BAD_REQUEST);
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new PasswordMismatchException("New password and confirm password do not match");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all refresh tokens — forces re-login on all devices
        refreshTokenRepository.revokeAllByUser(user);
        log.info("Password changed and all sessions revoked for: {}", email);
    }

    // ─── Logout / Deactivate ─────────────────────────────────────────────────

    @Override
    public void logout(String email) {
        User user = findUserByEmail(email);
        refreshTokenRepository.revokeAllByUser(user);
        log.info("User logged out: {}", email);
    }

    @Override
    public void deactivateAccount(String email) {
        User user = findUserByEmail(email);
        user.setIsActive(false);
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUser(user);
        log.info("Account deactivated: {}", email);
    }

    @Override
    public UserResponse reactivateAccount(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        user.setIsActive(true);
        user.setIsLocked(false);
        user.setFailedLoginAttempts(0);
        user.setLockExpiresAt(null);
        log.info("Account reactivated by admin: {}", user.getEmail());
        return mapToResponse(userRepository.save(user));
    }

    // ─── Token Validation (service-to-service) ────────────────────────────────

    @Override
    public String validateTokenAndGetEmail(String token) {
        try {
            String email = jwtService.extractEmail(token);
            if (email == null || jwtService.isTokenExpired(token)) {
                throw new InvalidTokenException("Token is invalid or expired");
            }
            return email;
        } catch (Exception e) {
            throw new InvalidTokenException("Token validation failed: " + e.getMessage());
        }
    }

    // ─── Private helpers ──────────────────────────────────────────────────────

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    private String createRefreshToken(User user, String deviceInfo) {
        String raw = UUID.randomUUID().toString();
        RefreshToken rt = RefreshToken.builder()
                .token(raw)
                .user(user)
                .expiresAt(LocalDateTime.now().plusDays(refreshTokenExpiryDays))
                .deviceInfo(deviceInfo)
                .build();
        refreshTokenRepository.save(rt);
        return raw;
    }

    private void handleFailedLogin(User user) {
        user.incrementFailedAttempts();
        if (user.getFailedLoginAttempts() >= maxFailedAttempts) {
            user.setIsLocked(true);
            user.setLockExpiresAt(LocalDateTime.now().plusMinutes(lockDurationMinutes));
            log.warn("Account locked due to {} failed attempts: {}", maxFailedAttempts, user.getEmail());
        }
        userRepository.save(user);
    }

    @Value("${jwt.access-token-expiry-ms:900000}")
    private long accessTokenExpiryMs;

    private AuthResponse buildAuthResponse(String accessToken, String refreshToken, User user) {
        return AuthResponse.of(accessToken, refreshToken, accessTokenExpiryMs / 1000, mapToResponse(user));
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .provider(user.getProvider())
                .profilePicUrl(user.getProfilePicUrl())
                .isActive(user.getIsActive())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}