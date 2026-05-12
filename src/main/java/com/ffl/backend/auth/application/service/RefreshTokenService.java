package com.ffl.backend.auth.application.service;

import com.ffl.backend.auth.domain.entity.RefreshToken;
import com.ffl.backend.auth.domain.repository.RefreshTokenRepository;
import com.ffl.backend.shared.exception.UnauthorizedException;
import com.ffl.backend.users.domain.entity.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final long REFRESH_TOKEN_EXPIRY_DAYS = 7;

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshToken createRefreshToken(
            User user
    ) {

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryDate(
                        LocalDateTime.now()
                                .plusDays(REFRESH_TOKEN_EXPIRY_DAYS)
                )
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken validateRefreshToken(
            String token
    ) {

        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(token)
                .orElseThrow(() ->
                        new UnauthorizedException("Invalid refresh token")
                );

        if (refreshToken.isRevoked()) {
            throw new UnauthorizedException("Refresh token revoked");
        }

        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Refresh token expired");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeUserTokens(
            User user
    ) {

        refreshTokenRepository.deleteByUser(user);
    }
}