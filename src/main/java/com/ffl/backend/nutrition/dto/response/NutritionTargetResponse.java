package com.ffl.backend.nutrition.dto.response;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class NutritionTargetResponse {

    private Integer bmr;

    private Integer tdee;

    private Integer targetCalories;

    private Integer proteinGrams;

    private Integer carbsGrams;

    private Integer fatsGrams;

    private BigDecimal waterLiters;

    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    private LocalDateTime calculatedAt;
}