package com.ffl.backend.auth.domain.repository;

import com.ffl.backend.auth.domain.entity.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenRepository
        extends JpaRepository<EmailVerificationToken, UUID> {

    Optional<EmailVerificationToken>
    findTopByEmailOrderByCreatedAtDesc(
            String email
    );

    Optional<EmailVerificationToken>
    findTopByEmailAndUsedFalseOrderByCreatedAtDesc(
            String email
    );

    Optional<EmailVerificationToken>
    findByVerifiedSignupTokenAndUsedFalse(
            String verifiedSignupToken
    );

    List<EmailVerificationToken>
    findAllByEmailAndUsedFalse(
            String email
    );

    void deleteAllByExpiryDateBefore(
            LocalDateTime dateTime
    );
}