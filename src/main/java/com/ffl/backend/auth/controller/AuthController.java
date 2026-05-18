package com.ffl.backend.auth.controller;

import com.ffl.backend.auth.application.service.AuthService;
import com.ffl.backend.auth.dto.request.CompleteSignupRequest;
import com.ffl.backend.auth.dto.request.ForgotPasswordRequest;
import com.ffl.backend.auth.dto.request.LoginRequest;
import com.ffl.backend.auth.dto.request.LogoutRequest;
import com.ffl.backend.auth.dto.request.RefreshTokenRequest;
import com.ffl.backend.auth.dto.request.ResetPasswordRequest;
import com.ffl.backend.auth.dto.request.SendSignupOtpRequest;
import com.ffl.backend.auth.dto.request.VerifyResetCodeRequest;
import com.ffl.backend.auth.dto.request.VerifySignupOtpRequest;
import com.ffl.backend.auth.dto.response.AuthResponse;
import com.ffl.backend.auth.dto.response.VerifySignupOtpResponse;
import com.ffl.backend.shared.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/send-signup-otp")
    public ResponseEntity<ApiResponse<Void>>
    sendSignupOtp(
            @Valid
            @RequestBody
            SendSignupOtpRequest request,
            HttpServletRequest httpServletRequest
    ) {

        authService.sendSignupOtp(
                request,
                extractClientIp(
                        httpServletRequest
                )
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("OTP sent successfully")
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-signup-otp")
    public ResponseEntity<ApiResponse<VerifySignupOtpResponse>>
    verifySignupOtp(
            @Valid
            @RequestBody
            VerifySignupOtpRequest request
    ) {

        VerifySignupOtpResponse verifyResponse =
                authService.verifySignupOtp(
                        request
                );

        ApiResponse<VerifySignupOtpResponse> response =
                ApiResponse.<VerifySignupOtpResponse>builder()
                        .success(true)
                        .message("OTP verified successfully")
                        .data(verifyResponse)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/complete-signup")
    public ResponseEntity<ApiResponse<AuthResponse>>
    completeSignup(
            @Valid
            @RequestBody
            CompleteSignupRequest request,
            HttpServletRequest httpServletRequest
    ) {

        AuthResponse authResponse =
                authService.completeSignup(
                        request,
                        extractClientIp(
                                httpServletRequest
                        )
                );

        ApiResponse<AuthResponse> response =
                ApiResponse.<AuthResponse>builder()
                        .success(true)
                        .message("Signup completed successfully")
                        .data(authResponse)
                        .build();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid
            @RequestBody
            LoginRequest request,
            HttpServletRequest httpServletRequest
    ) {

        AuthResponse authResponse =
                authService.login(
                        request,
                        extractClientIp(
                                httpServletRequest
                        )
                );

        ApiResponse<AuthResponse> response =
                ApiResponse.<AuthResponse>builder()
                        .success(true)
                        .message("Login successful")
                        .data(authResponse)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>>
    refreshToken(
            @Valid
            @RequestBody
            RefreshTokenRequest request
    ) {

        AuthResponse authResponse =
                authService.refreshAccessToken(
                        request.getRefreshToken()
                );

        ApiResponse<AuthResponse> response =
                ApiResponse.<AuthResponse>builder()
                        .success(true)
                        .message(
                                "Access token refreshed successfully"
                        )
                        .data(authResponse)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid
            @RequestBody
            LogoutRequest request,
            HttpServletRequest httpServletRequest
    ) {

        authService.logout(
                request.getRefreshToken(),
                extractClientIp(
                        httpServletRequest
                )
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Logout successful")
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>>
    forgotPassword(
            @Valid
            @RequestBody
            ForgotPasswordRequest request
    ) {

        authService.forgotPassword(
                request.getEmail()
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message(
                                "Password reset OTP sent successfully"
                        )
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-reset-code")
    public ResponseEntity<ApiResponse<Void>>
    verifyResetCode(
            @Valid
            @RequestBody
            VerifyResetCodeRequest request
    ) {

        authService.verifyResetCode(
                request.getEmail(),
                request.getCode()
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("OTP verified successfully")
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>>
    resetPassword(
            @Valid
            @RequestBody
            ResetPasswordRequest request,
            HttpServletRequest httpServletRequest
    ) {

        authService.resetPassword(
                request.getEmail(),
                request.getCode(),
                request.getNewPassword(),
                request.getConfirmPassword(),
                extractClientIp(
                        httpServletRequest
                )
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Password reset successful")
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    private String extractClientIp(
            HttpServletRequest request
    ) {

        String ipAddress =
                request.getRemoteAddr();

        if ("0:0:0:0:0:0:0:1".equals(ipAddress)) {
            return "127.0.0.1";
        }

        return ipAddress;
    }
}