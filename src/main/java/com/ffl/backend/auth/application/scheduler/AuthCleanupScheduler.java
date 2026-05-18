package com.ffl.backend.auth.application.scheduler;

import com.ffl.backend.auth.domain.repository.EmailVerificationTokenRepository;
import com.ffl.backend.auth.domain.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthCleanupScheduler {

    private final PasswordResetTokenRepository
            passwordResetTokenRepository;

    private final EmailVerificationTokenRepository
            emailVerificationTokenRepository;

    @Scheduled(cron = "0 0 */7 * * *")
    @Transactional
    public void cleanupExpiredAuthTokens() {

        LocalDateTime now = LocalDateTime.now();

        passwordResetTokenRepository
                .deleteAllByExpiryDateBefore(now);

        emailVerificationTokenRepository
                .deleteAllByExpiryDateBefore(now);

        log.info(
                "Expired auth tokens cleaned up successfully"
        );
    }
}