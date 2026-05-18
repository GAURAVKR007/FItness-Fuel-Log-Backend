package com.ffl.backend.infrastructure.security;

import com.ffl.backend.shared.security.UserPrincipal;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;
import org.springframework.lang.NonNull;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected boolean shouldNotFilter(
            @NonNull HttpServletRequest request
    ) {

        String path = request.getServletPath();

        return path.startsWith("/api/v1/auth/")
                || path.startsWith("/oauth2/")
                || path.startsWith("/login/oauth2/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String bearerToken =
                request.getHeader("Authorization");

        if (bearerToken != null
                && bearerToken.startsWith("Bearer ")) {

            String token =
                    bearerToken.substring(7);

            try {

                UUID userId =
                        jwtTokenProvider
                                .getUserIdFromToken(token);

                UserPrincipal principal =
                        new UserPrincipal(
                                userId,
                                null
                        );

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                principal,
                                null,
                                Collections.emptyList()
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

            } catch (ExpiredJwtException ex) {

                String ipAddress =
                        request.getRemoteAddr();

                if ("0:0:0:0:0:0:0:1"
                        .equals(ipAddress)) {

                    ipAddress = "127.0.0.1";
                }

                log.warn(
                        "Expired JWT token from IP: {}",
                        ipAddress
                );

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Token expired"
                );

                return;

            } catch (JwtException ex) {

                String ipAddress =
                        request.getRemoteAddr();

                if ("0:0:0:0:0:0:0:1"
                        .equals(ipAddress)) {

                    ipAddress = "127.0.0.1";
                }

                log.warn(
                        "Invalid JWT token from IP: {}",
                        ipAddress
                );

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid token"
                );

                return;
            }
        }

        filterChain.doFilter(
                request,
                response
        );
    }
}