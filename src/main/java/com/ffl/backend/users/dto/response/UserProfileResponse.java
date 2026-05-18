package com.ffl.backend.users.dto.response;

import com.ffl.backend.users.domain.enums.ActivityLevel;
import com.ffl.backend.users.domain.enums.Gender;
import com.ffl.backend.users.domain.enums.GoalType;
import com.ffl.backend.users.domain.enums.BmiCategory;
import lombok.Builder;
import lombok.Getter;


import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class UserProfileResponse {

    private String email;

    private String displayName;

    private LocalDate birthDate;

    private Gender gender;

    private Double heightCm;

    private BigDecimal bmi;

    private BmiCategory bmiCategory;

    private Double currentWeightKg;

    private Double goalWeightKg;

    private GoalType goalType;

    private ActivityLevel activityLevel;

    private Double weeklyGoalRate;
}