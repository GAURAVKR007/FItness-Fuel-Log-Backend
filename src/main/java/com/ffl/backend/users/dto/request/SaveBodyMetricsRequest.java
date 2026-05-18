package com.ffl.backend.users.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaveBodyMetricsRequest {

    @NotNull(message = "Height is required")
    @DecimalMin(
            value = "50.0",
            message = "Height must be at least 50 cm"
    )
    @DecimalMax(
            value = "300.0",
            message = "Height cannot exceed 300 cm"
    )
    private Double heightCm;

    @NotNull(message = "Current weight is required")
    @DecimalMin(
            value = "20.0",
            message = "Weight must be at least 20 kg"
    )
    @DecimalMax(
            value = "500.0",
            message = "Weight cannot exceed 500 kg"
    )
    private Double currentWeightKg;
}