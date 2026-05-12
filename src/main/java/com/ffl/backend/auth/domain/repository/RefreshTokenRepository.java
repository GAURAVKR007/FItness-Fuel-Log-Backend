package com.ffl.backend.auth.domain.repository;

import com.ffl.backend.auth.domain.entity.RefreshToken;
import com.ffl.backend.users.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);
}