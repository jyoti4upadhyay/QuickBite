package com.quickbite.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.quickbite.auth.entity.User;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Safe user projection – never exposes passwordHash.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private User.Role role;
    private User.AuthProvider provider;
    private String profilePicUrl;
    private Boolean isActive;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
