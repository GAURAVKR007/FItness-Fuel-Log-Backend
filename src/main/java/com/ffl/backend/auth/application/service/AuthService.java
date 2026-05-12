package com.ffl.backend.auth.application.service;

import com.ffl.backend.auth.domain.entity.RefreshToken;
import com.ffl.backend.auth.dto.request.LoginRequest;
import com.ffl.backend.auth.dto.request.SignupRequest;
import com.ffl.backend.auth.dto.response.AuthResponse;
import com.ffl.backend.infrastructure.mail.MailService;
import com.ffl.backend.infrastructure.security.JwtTokenProvider;
import com.ffl.backend.shared.exception.BadRequestException;
import com.ffl.backend.shared.exception.UnauthorizedException;
import com.ffl.backend.users.domain.entity.User;
import com.ffl.backend.users.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtTokenProvider jwtTokenProvider;

    private final RefreshTokenService refreshTokenService;

    private final PasswordResetService passwordResetService;

    private final MailService mailService;

    public AuthResponse signup(SignupRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .build();

        userRepository.save(user);

        String accessToken = jwtTokenProvider.generateToken(
                user.getId(),
                user.getEmail()
        );

        RefreshToken refreshToken =
                refreshTokenService.createRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid email or password"
                        )
                );

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        String accessToken = jwtTokenProvider.generateToken(
                user.getId(),
                user.getEmail()
        );

        RefreshToken refreshToken =
                refreshTokenService.createRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }

    public AuthResponse refreshAccessToken(
            String refreshTokenValue
    ) {

        RefreshToken refreshToken =
                refreshTokenService.validateRefreshToken(
                        refreshTokenValue
                );

        User user = refreshToken.getUser();

        String newAccessToken = jwtTokenProvider.generateToken(
                user.getId(),
                user.getEmail()
        );

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }

    public void logout(
            String refreshTokenValue
    ) {

        RefreshToken refreshToken =
                refreshTokenService.validateRefreshToken(
                        refreshTokenValue
                );

        User user = refreshToken.getUser();

        refreshTokenService.revokeUserTokens(user);
    }

    public void forgotPassword(
            String email
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException("User not found")
                );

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
                        new BadRequestException("User not found")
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
            String confirmPassword
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException("User not found")
                );

        passwordResetService.resetPassword(
                user,
                code,
                newPassword,
                confirmPassword
        );
    }
}