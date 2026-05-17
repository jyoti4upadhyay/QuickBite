package com.quickbite.auth.oauth2;

import com.quickbite.auth.entity.RefreshToken;
import com.quickbite.auth.entity.User;
import com.quickbite.auth.repository.RefreshTokenRepository;
import com.quickbite.auth.repository.UserRepository;
import com.quickbite.auth.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Called by Spring Security after a successful OAuth2 login.
 *
 * Issues a JWT access token + refresh token, then redirects the browser to
 * the configured frontend callback URL with both tokens as query params:
 *
 *   http://localhost:3000/oauth2/callback?token=eyJ...&refreshToken=abc...
 *
 * The frontend stores these tokens and uses them for subsequent API calls.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.oauth2.redirect-uri:http://localhost:3000/oauth2/callback}")
    private String redirectUri;

    @Value("${jwt.refresh-token-expiry-days:7}")
    private int refreshTokenExpiryDays;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        if (email == null) {
            log.error("OAuth2 success handler: email attribute missing");
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Email not available from OAuth2 provider");
            return;
        }

        User user = userRepository.findByEmail(email).orElseThrow(() ->
                new RuntimeException("User not found after OAuth2 login: " + email));

        // Update last login
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Generate JWT access token
        String accessToken = jwtService.generateAccessToken(user);

        // Generate and persist refresh token
        String rawRefreshToken = UUID.randomUUID().toString();
        RefreshToken refreshToken = RefreshToken.builder()
                .token(rawRefreshToken)
                .user(user)
                .expiresAt(LocalDateTime.now().plusDays(refreshTokenExpiryDays))
                .deviceInfo(request.getHeader("User-Agent"))
                .build();
        refreshTokenRepository.save(refreshToken);

        log.info("OAuth2 login success for user: {} ({})", email, user.getProvider());

        // Redirect to frontend with tokens
        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("token", accessToken)
                .queryParam("refreshToken", rawRefreshToken)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}