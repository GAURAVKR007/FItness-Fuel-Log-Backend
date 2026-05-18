package com.ffl.backend.infrastructure.security.oauth;

import com.ffl.backend.auth.application.service.AuthAuditService;
import com.ffl.backend.auth.application.service.RefreshTokenService;
import com.ffl.backend.auth.domain.entity.RefreshToken;
import com.ffl.backend.auth.domain.enums.AuthAuditEventType;
import com.ffl.backend.auth.domain.enums.AuthProvider;
import com.ffl.backend.infrastructure.security.JwtTokenProvider;
import com.ffl.backend.shared.exception.BadRequestException;
import com.ffl.backend.users.domain.entity.User;
import com.ffl.backend.users.domain.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler
        extends SimpleUrlAuthenticationSuccessHandler {

    private static final String
            FRONTEND_REDIRECT_URL =
            "http://localhost:3000/oauth-success";

    private final UserRepository userRepository;

    private final JwtTokenProvider jwtTokenProvider;

    private final RefreshTokenService refreshTokenService;

    private final AuthAuditService
            authAuditService;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        OAuth2User oauth2User =
                (OAuth2User) authentication.getPrincipal();

        String email =
                oauth2User.getAttribute("email");

        if (email == null) {

            throw new BadRequestException(
                    "Google account email is missing"
            );
        }

        email = email.toLowerCase().trim();

        final String normalizedEmail = email;

        User user = userRepository.findByEmail(
                        normalizedEmail
                )
                .orElseGet(() -> {

                    User newUser = User.builder()
                            .email(normalizedEmail)
                            .password(
                                    UUID.randomUUID().toString()
                            )
                            .enabled(true)
                            .authProvider(
                                    AuthProvider.GOOGLE
                            )
                            .build();

                    return userRepository.save(newUser);
                });

        String accessToken =
                jwtTokenProvider.generateToken(
                        user.getId(),
                        user.getEmail()
                );

        RefreshToken refreshToken =
                refreshTokenService
                        .createRefreshToken(user);

        String ipAddress =
                request.getRemoteAddr();

        if ("0:0:0:0:0:0:0:1".equals(ipAddress)) {

            ipAddress = "127.0.0.1";
        }

        authAuditService.log(
                AuthAuditEventType.GOOGLE_LOGIN,
                user,
                ipAddress
        );

        log.info(
                """

                [GOOGLE_LOGIN_SUCCESS]
                email={}
                ip={}
                """,
                user.getEmail(),
                ipAddress
        );

        String redirectUrl =
                UriComponentsBuilder
                        .fromUriString(
                                FRONTEND_REDIRECT_URL
                        )
                        .queryParam(
                                "accessToken",
                                accessToken
                        )
                        .queryParam(
                                "refreshToken",
                                refreshToken.getToken()
                        )
                        .build()
                        .toUriString();

        getRedirectStrategy().sendRedirect(
                request,
                response,
                redirectUrl
        );
    }
}