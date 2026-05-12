package com.ffl.backend.auth.application.service;

import com.ffl.backend.auth.domain.entity.PasswordResetToken;
import com.ffl.backend.auth.domain.repository.PasswordResetTokenRepository;
import com.ffl.backend.shared.exception.BadRequestException;
import com.ffl.backend.users.domain.entity.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final int OTP_EXPIRY_MINUTES = 10;

    private static final int OTP_RESEND_COOLDOWN_SECONDS = 30;

    private final PasswordResetTokenRepository passwordResetTokenRepository;

    private final PasswordEncoder passwordEncoder;

    private final RefreshTokenService refreshTokenService;

    @Transactional
    public String createPasswordResetOtp(
            User user
    ) {

        passwordResetTokenRepository
                .findTopByUserOrderByCreatedAtDesc(user)
                .ifPresent(existingToken -> {

                    LocalDateTime cooldownTime =
                            existingToken.getCreatedAt()
                                    .plusSeconds(
                                            OTP_RESEND_COOLDOWN_SECONDS
                                    );

                    if (cooldownTime.isAfter(LocalDateTime.now())) {

                        long secondsLeft =
                                java.time.Duration.between(
                                        LocalDateTime.now(),
                                        cooldownTime
                                ).getSeconds();

                        throw new BadRequestException(
                                "Please wait "
                                        + secondsLeft
                                        + " seconds before requesting another OTP"
                        );
                    }
                });

        passwordResetTokenRepository
                .findAllByUserAndUsedFalse(user)
                .forEach(token -> token.setUsed(true));

        String otp = generateOtp();

        PasswordResetToken resetToken =
                PasswordResetToken.builder()
                        .code(passwordEncoder.encode(otp))
                        .user(user)
                        .expiryDate(
                                LocalDateTime.now()
                                        .plusMinutes(
                                                OTP_EXPIRY_MINUTES
                                        )
                        )
                        .used(false)
                        .build();

        passwordResetTokenRepository.save(resetToken);

        return otp;
    }

    public void verifyResetCode(
            User user,
            String code
    ) {

        PasswordResetToken resetToken =
                passwordResetTokenRepository
                        .findByUserAndUsedFalse(user)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Invalid or expired OTP"
                                )
                        );

        if (resetToken.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            throw new BadRequestException(
                    "OTP has expired"
            );
        }

        boolean matches = passwordEncoder.matches(
                code,
                resetToken.getCode()
        );

        if (!matches) {
            throw new BadRequestException(
                    "Invalid OTP"
            );
        }
    }

    @Transactional
    public void resetPassword(
            User user,
            String code,
            String newPassword,
            String confirmPassword
    ) {

        if (!newPassword.equals(confirmPassword)) {
            throw new BadRequestException(
                    "Passwords do not match"
            );
        }

        PasswordResetToken resetToken =
                passwordResetTokenRepository
                        .findByUserAndUsedFalse(user)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Invalid or expired OTP"
                                )
                        );

        if (resetToken.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            throw new BadRequestException(
                    "OTP has expired"
            );
        }

        boolean matches = passwordEncoder.matches(
                code,
                resetToken.getCode()
        );

        if (!matches) {
            throw new BadRequestException(
                    "Invalid OTP"
            );
        }

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );

        resetToken.setUsed(true);

        refreshTokenService.revokeUserTokens(user);
    }

    private String generateOtp() {

        SecureRandom secureRandom = new SecureRandom();

        int otp = 100000 + secureRandom.nextInt(900000);

        return String.valueOf(otp);
    }
}