package com.quickbite.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.quickbite.auth.entity.User;
import lombok.*;

/**
 * Returned on successful login or token refresh.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Long expiresIn;          // seconds until access token expires
    private UserResponse user;

    @Builder.Default
    private String tokenType_ = "Bearer";

    // Convenience builder initialiser
    public static AuthResponse of(String accessToken,
                                  String refreshToken,
                                  Long expiresIn,
                                  UserResponse user) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .user(user)
                .build();
    }
}