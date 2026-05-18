package com.ffl.backend.users.dto.request;

import com.ffl.backend.users.domain.enums.ActivityLevel;
import com.ffl.backend.users.domain.enums.GoalType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveGoalsRequest {

    @NotNull(message = "Goal type is required")
    private GoalType goalType;

    @NotNull(message = "Goal weight is required")
    @DecimalMin(
            value = "20.0",
            message = "Goal weight must be at least 20 kg"
    )
    @DecimalMax(
            value = "500.0",
            message = "Goal weight cannot exceed 500 kg"
    )
    private Double goalWeightKg;

    @NotNull(message = "Activity level is required")
    private ActivityLevel activityLevel;

    @NotNull(message = "Weekly goal rate is required")
    @DecimalMin(
            value = "0.1",
            message = "Weekly goal rate must be at least 0.1 kg"
    )
    @DecimalMax(
            value = "2.0",
            message = "Weekly goal rate cannot exceed 2 kg"
    )
    private Double weeklyGoalRate;
}