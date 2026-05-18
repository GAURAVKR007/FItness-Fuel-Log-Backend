package com.ffl.backend.nutrition_tracking.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FoodSearchResponse {

    private String foodId;

    private String foodName;

    private FoodNutrientsResponse nutrients;

    private String servingDescription;
}