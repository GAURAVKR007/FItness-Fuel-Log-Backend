package com.ffl.backend.auth.domain.repository;

import com.ffl.backend.auth.domain.entity.PasswordResetToken;
import com.ffl.backend.users.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findTopByUserOrderByCreatedAtDesc(
            User user
    );

    Optional<PasswordResetToken> findByUserAndUsedFalse(
            User user
    );

    List<PasswordResetToken> findAllByUserAndUsedFalse(
            User user
    );

    void deleteAllByExpiryDateBefore(
            LocalDateTime dateTime
    );
}