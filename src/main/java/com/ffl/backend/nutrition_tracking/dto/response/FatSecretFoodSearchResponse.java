package com.ffl.backend.nutrition_tracking.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class FatSecretFoodSearchResponse {

    private Foods foods;

    @Getter
    @Setter
    public static class Foods {

        private List<Food> food;
    }

    @Getter
    @Setter
    public static class Food {

        @JsonProperty("food_id")
        private String foodId;

        @JsonProperty("food_name")
        private String foodName;

        @JsonProperty("food_description")
        private String foodDescription;

        @JsonProperty("food_type")
        private String foodType;

        @JsonProperty("brand_name")
        private String brandName;
    }
}