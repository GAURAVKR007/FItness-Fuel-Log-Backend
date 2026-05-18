package com.ffl.backend.auth.dto.request;

import com.ffl.backend.shared.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompleteSignupRequest {

    @NotBlank(message = "Signup session is required")
    private String verifiedSignupToken;

    @ValidPassword
    private String password;
}