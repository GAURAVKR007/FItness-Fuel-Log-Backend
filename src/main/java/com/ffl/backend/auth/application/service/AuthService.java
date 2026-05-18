package com.ffl.backend.auth.application.service;

import com.ffl.backend.auth.domain.entity.RefreshToken;
import com.ffl.backend.auth.domain.enums.AuthAuditEventType;
import com.ffl.backend.auth.domain.enums.AuthProvider;
import com.ffl.backend.auth.dto.request.CompleteSignupRequest;
import com.ffl.backend.auth.dto.request.LoginRequest;
import com.ffl.backend.auth.dto.request.SendSignupOtpRequest;
import com.ffl.backend.auth.dto.request.VerifySignupOtpRequest;
import com.ffl.backend.auth.dto.response.AuthResponse;
import com.ffl.backend.auth.dto.response.VerifySignupOtpResponse;
import com.ffl.backend.infrastructure.mail.MailService;
import com.ffl.backend.infrastructure.rate_limit.RateLimitService;
import com.ffl.backend.infrastructure.security.JwtTokenProvider;
import com.ffl.backend.shared.exception.BadRequestException;
import com.ffl.backend.shared.exception.UnauthorizedException;
import com.ffl.backend.users.domain.entity.User;
import com.ffl.backend.users.domain.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtTokenProvider jwtTokenProvider;

    private final RefreshTokenService refreshTokenService;

    private final PasswordResetService passwordResetService;

    private final EmailVerificationService
            emailVerificationService;

    private final MailService mailService;

    private final RateLimitService
            rateLimitService;

    private final AuthAuditService
            authAuditService;

    public void sendSignupOtp(
            SendSignupOtpRequest request,
            String ipAddress
    ) {

        rateLimitService.validateRateLimit(
                "rate_limit:signup:" + ipAddress,
                5,
                Duration.ofMinutes(20)
        );

        String email =
                request.getEmail()
                        .toLowerCase()
                        .trim();

        if (userRepository.existsByEmail(email)) {

            throw new BadRequestException(
                    "Email already exists"
            );
        }

        String otp =
                emailVerificationService
                        .createSignupOtp(email);

        mailService.sendEmailVerificationOtp(
                email,
                otp
        );
    }

    public VerifySignupOtpResponse verifySignupOtp(
            VerifySignupOtpRequest request
    ) {

        String verifiedSignupToken =
                emailVerificationService
                        .verifySignupOtp(
                                request.getEmail(),
                                request.getCode()
                        );

        return VerifySignupOtpResponse.builder()
                .verifiedSignupToken(
                        verifiedSignupToken
                )
                .build();
    }

    @Transactional
    public AuthResponse completeSignup(
            CompleteSignupRequest request,
            String ipAddress
    ) {

        String email =
                emailVerificationService
                        .validateVerifiedSignupToken(
                                request.getVerifiedSignupToken()
                        );

        if (userRepository.existsByEmail(email)) {

            throw new BadRequestException(
                    "Email already exists"
            );
        }

        User user = User.builder()
                .email(email)
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .enabled(true)
                .authProvider(
                        AuthProvider.LOCAL
                )
                .build();

        userRepository.save(user);

        String accessToken =
                jwtTokenProvider.generateToken(
                        user.getId(),
                        user.getEmail()
                );

        RefreshToken refreshToken =
                refreshTokenService
                        .createRefreshToken(user);

        authAuditService.log(
                AuthAuditEventType.SIGNUP_SUCCESS,
                user,
                ipAddress
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(
                        refreshToken.getToken()
                )
                .tokenType("Bearer")
                .email(user.getEmail())
                .fullName(null)
                .build();
    }

    public AuthResponse login(
            LoginRequest request,
            String ipAddress
    ) {

        rateLimitService.validateRateLimit(
                "rate_limit:login:" + ipAddress,
                20,
                Duration.ofMinutes(5)
        );

        User user = userRepository.findByEmail(
                        request.getEmail()
                )
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid email or password"
                        )
                );

        rateLimitService.validateLoginLock(
                user.getEmail()
        );

        if (user.getAuthProvider()
                == AuthProvider.GOOGLE) {

            throw new BadRequestException(
                    "Please login using Google"
            );
        }

        boolean passwordMatches =
                passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword()
                );

        if (!passwordMatches) {

            rateLimitService
                    .incrementFailedLoginAttempts(
                            user.getEmail()
                    );

            authAuditService.log(
                    AuthAuditEventType.LOGIN_FAILED,
                    user,
                    ipAddress
            );

            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        rateLimitService.clearFailedLoginAttempts(
                user.getEmail()
        );

        String accessToken =
                jwtTokenProvider.generateToken(
                        user.getId(),
                        user.getEmail()
                );

        RefreshToken refreshToken =
                refreshTokenService
                        .createRefreshToken(user);

        authAuditService.log(
                AuthAuditEventType.LOGIN_SUCCESS,
                user,
                ipAddress
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(
                        refreshToken.getToken()
                )
                .tokenType("Bearer")
                .email(user.getEmail())
                .fullName(null)
                .build();
    }

    @Transactional
    public AuthResponse refreshAccessToken(
            String refreshTokenValue
    ) {

        RefreshToken oldRefreshToken =
                refreshTokenService
                        .validateRefreshToken(
                                refreshTokenValue
                        );

        User user = oldRefreshToken.getUser();

        refreshTokenService
                .revokeRefreshToken(
                        oldRefreshToken
                );

        String newAccessToken =
                jwtTokenProvider.generateToken(
                        user.getId(),
                        user.getEmail()
                );

        RefreshToken newRefreshToken =
                refreshTokenService
                        .createRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(
                        newRefreshToken.getToken()
                )
                .tokenType("Bearer")
                .email(user.getEmail())
                .fullName(null)
                .build();
    }

    public void logout(
            String refreshTokenValue,
            String ipAddress
    ) {

        RefreshToken refreshToken =
                refreshTokenService
                        .validateRefreshToken(
                                refreshTokenValue
                        );

        User user = refreshToken.getUser();

        authAuditService.log(
                AuthAuditEventType.LOGOUT,
                user,
                ipAddress
        );

        refreshTokenService
                .revokeUserTokens(user);
    }

    public void forgotPassword(
            String email
    ) {

        rateLimitService.validateRateLimit(
                "rate_limit:forgot-password:" + email,
                3,
                Duration.ofMinutes(5)
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"
                        )
                );

        if (user.getAuthProvider()
                == AuthProvider.GOOGLE) {

            throw new BadRequestException(
                    "Password reset is not available for Google accounts"
            );
        }

        String otp =
                passwordResetService
                        .createPasswordResetOtp(user);

        mailService.sendPasswordResetOtp(
                user.getEmail(),
                otp
        );
    }

    public void verifyResetCode(
            String email,
            String code
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"
                        )
                );

        passwordResetService.verifyResetCode(
                user,
                code
        );
    }

    public void resetPassword(
            String email,
            String code,
            String newPassword,
            String confirmPassword,
            String ipAddress
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"
                        )
                );

        passwordResetService.resetPassword(
                user,
                code,
                newPassword,
                confirmPassword
        );

        authAuditService.log(
                AuthAuditEventType.PASSWORD_RESET,
                user,
                ipAddress
        );
    }
}