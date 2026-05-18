package com.ffl.backend.nutrition_tracking.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FoodNutrientsResponse {

    private Integer calories;

    private Double protein;

    private Double carbs;

    private Double fats;
}