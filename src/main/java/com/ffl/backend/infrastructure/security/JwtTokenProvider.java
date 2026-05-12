package com.ffl.backend.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    private static final SecretKey SECRET_KEY =
            Keys.hmacShaKeyFor(
                    "myVerySecretKeyForJwtTokenGeneration123"
                            .getBytes()
            );

    private static final long EXPIRATION =
            1000 * 60 * 60 * 24;

    public String generateToken(
            UUID userId,
            String email
    ) {

        Date now = new Date();

        Date expiryDate = new Date(
                now.getTime() + EXPIRATION
        );

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(SECRET_KEY)
                .compact();
    }

    public UUID getUserIdFromToken(String token) {

        Claims claims = Jwts.parser()
                .verifyWith(SECRET_KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return UUID.fromString(claims.getSubject());
    }

    public boolean validateToken(String token) {

        try {

            Jwts.parser()
                    .verifyWith(SECRET_KEY)
                    .build()
                    .parseSignedClaims(token);

            return true;

        } catch (Exception ex) {

            return false;
        }
    }
}