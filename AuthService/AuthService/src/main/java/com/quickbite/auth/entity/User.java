package com.quickbite.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Core User entity representing all platform participants.
 *
 * Roles:
 *   GUEST            – unauthenticated, read-only (no DB record)
 *   CUSTOMER         – places orders, manages wallet
 *   RESTAURANT_OWNER – manages restaurant profile & menu
 *   DELIVERY_AGENT   – fulfils deliveries
 *   ADMIN            – full platform management
 *
 * Provider values:
 *   LOCAL  – email/password registration
 *   GOOGLE – Google OAuth2
 *   GITHUB – GitHub OAuth2
 */
@Entity
@Table(
        name = "users",
        indexes = {
                @Index(name = "idx_users_email",       columnList = "email",        unique = true),
                @Index(name = "idx_users_phone",       columnList = "phone"),
                @Index(name = "idx_users_role",        columnList = "role"),
                @Index(name = "idx_users_is_active",   columnList = "is_active")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"passwordHash"})
@EqualsAndHashCode(of = "id")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", length = 255)
    private String passwordHash;

    @Column(name = "phone", length = 15)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    /**
     * OAuth2 provider. Null / LOCAL for email+password users.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 20)
    @Builder.Default
    private AuthProvider provider = AuthProvider.LOCAL;

    /**
     * OAuth2 provider-specific subject ID.
     */
    @Column(name = "provider_id", length = 255)
    private String providerId;

    @Column(name = "profile_pic_url", length = 500)
    private String profilePicUrl;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Account soft-lock: set after N consecutive failed logins.
     */
    @Column(name = "is_locked", nullable = false)
    @Builder.Default
    private Boolean isLocked = false;

    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    @Column(name = "lock_expires_at")
    private LocalDateTime lockExpiresAt;

    /**
     * Timestamp of last successful login (for audit trail).
     */
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── Helper methods ──────────────────────────────────────────────────────

    public boolean isOAuthUser() {
        return provider != AuthProvider.LOCAL;
    }

    public boolean isAccountLocked() {
        if (!isLocked) return false;
        if (lockExpiresAt != null && LocalDateTime.now().isAfter(lockExpiresAt)) {
            // Lock has naturally expired
            isLocked = false;
            failedLoginAttempts = 0;
            return false;
        }
        return true;
    }

    public void incrementFailedAttempts() {
        this.failedLoginAttempts++;
    }

    public void resetFailedAttempts() {
        this.failedLoginAttempts = 0;
        this.isLocked = false;
        this.lockExpiresAt = null;
    }

    // ── Enums ──────────────────────────────────────────────────────────────

    public enum Role {
        CUSTOMER,
        RESTAURANT_OWNER,
        DELIVERY_AGENT,
        ADMIN
    }

    public enum AuthProvider {
        LOCAL,
        GOOGLE,
        GITHUB
    }
}