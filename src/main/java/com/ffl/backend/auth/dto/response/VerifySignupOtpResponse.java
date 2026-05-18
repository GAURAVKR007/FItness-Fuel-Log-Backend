package com.ffl.backend.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class VerifySignupOtpResponse {

    private String verifiedSignupToken;
}