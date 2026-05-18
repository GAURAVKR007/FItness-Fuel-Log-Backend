package com.ffl.backend.auth.application.service;

import com.ffl.backend.auth.domain.entity.EmailVerificationToken;
import com.ffl.backend.auth.domain.repository.EmailVerificationTokenRepository;
import com.ffl.backend.shared.exception.BadRequestException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private static final int OTP_EXPIRY_MINUTES = 10;

    private static final int OTP_RESEND_COOLDOWN_SECONDS = 30;

    private final EmailVerificationTokenRepository
            emailVerificationTokenRepository;

    private final PasswordEncoder passwordEncoder;

    @Transactional
    public String createSignupOtp(
            String email
    ) {

        email = email.toLowerCase().trim();

        emailVerificationTokenRepository
                .findTopByEmailOrderByCreatedAtDesc(email)
                .ifPresent(existingToken -> {

                    LocalDateTime cooldownTime =
                            existingToken.getCreatedAt()
                                    .plusSeconds(
                                            OTP_RESEND_COOLDOWN_SECONDS
                                    );

                    if (cooldownTime.isAfter(
                            LocalDateTime.now()
                    )) {

                        long secondsLeft =
                                Duration.between(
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

        emailVerificationTokenRepository
                .findAllByEmailAndUsedFalse(email)
                .forEach(token -> token.setUsed(true));

        String otp = generateOtp();

        EmailVerificationToken token =
                EmailVerificationToken.builder()
                        .email(email)
                        .code(
                                passwordEncoder.encode(otp)
                        )
                        .used(false)
                        .verified(false)
                        .verifiedSignupToken(null)
                        .expiryDate(
                                LocalDateTime.now()
                                        .plusMinutes(
                                                OTP_EXPIRY_MINUTES
                                        )
                        )
                        .build();

        emailVerificationTokenRepository.save(token);

        return otp;
    }

    @Transactional
    public String verifySignupOtp(
            String email,
            String code
    ) {

        email = email.toLowerCase().trim();

        EmailVerificationToken token =
                emailVerificationTokenRepository
                        .findTopByEmailAndUsedFalseOrderByCreatedAtDesc(
                                email
                        )
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Invalid or expired OTP"
                                )
                        );

        if (token.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            throw new BadRequestException(
                    "OTP has expired"
            );
        }

        boolean matches =
                passwordEncoder.matches(
                        code,
                        token.getCode()
                );

        if (!matches) {

            throw new BadRequestException(
                    "Invalid OTP"
            );
        }

        String verifiedSignupToken =
                UUID.randomUUID().toString();

        token.setVerified(true);

        token.setVerifiedSignupToken(
                verifiedSignupToken
        );

        emailVerificationTokenRepository.save(token);

        return verifiedSignupToken;
    }

    @Transactional
    public String validateVerifiedSignupToken(
            String verifiedSignupToken
    ) {

        EmailVerificationToken token =
                emailVerificationTokenRepository
                        .findByVerifiedSignupTokenAndUsedFalse(
                                verifiedSignupToken
                        )
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Invalid signup session"
                                )
                        );

        if (!token.isVerified()) {

            throw new BadRequestException(
                    "Email is not verified"
            );
        }

        if (token.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            throw new BadRequestException(
                    "Signup session expired"
            );
        }

        token.setUsed(true);

        emailVerificationTokenRepository.save(token);

        return token.getEmail();
    }

    private String generateOtp() {

        SecureRandom secureRandom =
                new SecureRandom();

        int otp =
                10000
                        + secureRandom.nextInt(90000);

        return String.valueOf(otp);
    }
}