package com.quickbite.auth.config;

import com.quickbite.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Background job that periodically removes expired and revoked
 * refresh tokens to keep the table lean.
 *
 * Runs daily at 02:00 AM server time.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupJob {

    private final RefreshTokenRepository refreshTokenRepository;

    @Scheduled(cron = "0 0 2 * * *")   // 02:00 AM every day
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Running refresh token cleanup job");
        refreshTokenRepository.deleteExpiredAndRevoked(LocalDateTime.now());
        log.info("Refresh token cleanup complete");
    }
}