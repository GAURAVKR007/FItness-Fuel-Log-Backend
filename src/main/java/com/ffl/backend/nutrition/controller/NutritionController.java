package com.ffl.backend.nutrition.controller;

import com.ffl.backend.nutrition.application.service.NutritionTargetService;
import com.ffl.backend.nutrition.dto.response.NutritionTargetResponse;
import com.ffl.backend.shared.annotation.CurrentUser;
import com.ffl.backend.shared.response.ApiResponse;
import com.ffl.backend.shared.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final NutritionTargetService
            nutritionTargetService;

    @GetMapping("/targets")
    public ResponseEntity<
            ApiResponse<NutritionTargetResponse>
            >
    getTargets(

            @CurrentUser
            UserPrincipal userPrincipal
    ) {

        NutritionTargetResponse response =
                nutritionTargetService
                        .getTargets(
                                userPrincipal.getUserId()
                        );

        ApiResponse<NutritionTargetResponse>
                apiResponse =
                ApiResponse
                        .<NutritionTargetResponse>
                                builder()
                        .success(true)
                        .message(
                                "Nutrition targets fetched successfully"
                        )
                        .data(response)
                        .build();

        return ResponseEntity.ok(
                apiResponse
        );
    }
}