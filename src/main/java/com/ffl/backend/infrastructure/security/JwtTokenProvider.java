package com.ffl.backend.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final SecurityProperties securityProperties;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {

        this.secretKey =
                Keys.hmacShaKeyFor(
                        securityProperties
                                .getSecret()
                                .getBytes()
                );
    }

    public String generateToken(
            UUID userId,
            String email
    ) {

        Date now = new Date();

        Date expiryDate = new Date(
                now.getTime()
                        + securityProperties
                        .getAccessTokenExpiration()
        );

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    public UUID getUserIdFromToken(
            String token
    ) {

        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return UUID.fromString(
                claims.getSubject()
        );
    }

    public boolean validateToken(
            String token
    ) {

        try {

            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);

            return true;

        } catch (Exception ex) {

            return false;
        }
    }
}