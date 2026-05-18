package com.ffl.backend.users.dto.response;

import com.ffl.backend.users.domain.enums.OnboardingStep;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserMeResponse {

    private String email;

    private String displayName;

    private boolean onboardingCompleted;

    private OnboardingStep onboardingStep;

    private OnboardingStep nextStep;
}