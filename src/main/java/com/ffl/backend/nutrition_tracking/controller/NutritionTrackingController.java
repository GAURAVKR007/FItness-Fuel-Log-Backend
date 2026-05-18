package com.ffl.backend.nutrition_tracking.controller;

import com.ffl.backend.nutrition_tracking.dto.response.FoodSearchResponse;
import com.ffl.backend.nutrition_tracking.service.NutritionTrackingService;
import com.ffl.backend.shared.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/nutrition-tracking")
@RequiredArgsConstructor
public class NutritionTrackingController {

    private final NutritionTrackingService
            nutritionTrackingService;

    @GetMapping("/foods/search")
    public ResponseEntity<
            ApiResponse<List<FoodSearchResponse>>
            >
    searchFoods(

            @RequestParam
            String q
    ) {

        List<FoodSearchResponse>
                foods =
                nutritionTrackingService
                        .searchFoods(
                                q
                        );

        ApiResponse<List<FoodSearchResponse>>
                response =
                ApiResponse
                        .<List<FoodSearchResponse>>
                                builder()
                        .success(true)
                        .message(
                                "Foods fetched successfully"
                        )
                        .data(
                                foods
                        )
                        .build();

        return ResponseEntity.ok(
                response
        );
    }
}