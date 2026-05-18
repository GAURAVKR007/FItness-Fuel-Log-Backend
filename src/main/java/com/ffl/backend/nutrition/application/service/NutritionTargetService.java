package com.ffl.backend.nutrition.application.service;

import com.ffl.backend.nutrition.domain.entity.NutritionTarget;
import com.ffl.backend.nutrition.domain.repository.NutritionTargetRepository;
import com.ffl.backend.users.domain.entity.UserProfile;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ffl.backend.nutrition.dto.response.NutritionTargetResponse;
import com.ffl.backend.shared.exception.ResourceNotFoundException;
import java.util.UUID;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NutritionTargetService {

    private final NutritionTargetRepository
            nutritionTargetRepository;

    private final NutritionCalculationService
            nutritionCalculationService;

    @Transactional
    public void generateTargets(
            UserProfile userProfile
    ) {

        Integer bmr =
                nutritionCalculationService
                        .calculateBmr(
                                userProfile
                        );

        Integer tdee =
                nutritionCalculationService
                        .calculateTdee(
                                bmr,
                                userProfile
                                        .getActivityLevel()
                        );

        Integer targetCalories =
                nutritionCalculationService
                        .calculateTargetCalories(
                                tdee,
                                userProfile
                                        .getGoalType()
                        );

        Integer proteinGrams =
                nutritionCalculationService
                        .calculateProteinGrams(
                                userProfile
                        );

        Integer fatsGrams =
                nutritionCalculationService
                        .calculateFatsGrams(
                                targetCalories
                        );

        Integer carbsGrams =
                nutritionCalculationService
                        .calculateCarbsGrams(
                                targetCalories,
                                proteinGrams,
                                fatsGrams
                        );

        NutritionTarget nutritionTarget =
                nutritionTargetRepository
                        .findByUserId(
                                userProfile
                                        .getUser()
                                        .getId()
                        )
                        .orElse(
                                NutritionTarget
                                        .builder()
                                        .user(
                                                userProfile
                                                        .getUser()
                                        )
                                        .build()
                        );

        nutritionTarget.setBmr(
                bmr
        );

        nutritionTarget.setTdee(
                tdee
        );

        nutritionTarget.setTargetCalories(
                targetCalories
        );

        nutritionTarget.setProteinGrams(
                proteinGrams
        );

        nutritionTarget.setCarbsGrams(
                carbsGrams
        );

        nutritionTarget.setFatsGrams(
                fatsGrams
        );

        nutritionTarget.setWaterLiters(
                nutritionCalculationService
                        .calculateWaterLiters(
                                userProfile
                        )
        );

        nutritionTarget.setCalculatedAt(
                LocalDateTime.now()
        );

        nutritionTargetRepository.save(
                nutritionTarget
        );
    }

    public NutritionTargetResponse getTargets(
            UUID userId
    ) {

        NutritionTarget nutritionTarget =
                nutritionTargetRepository
                        .findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Nutrition targets not found"
                                )
                        );

        return NutritionTargetResponse.builder()
                .bmr(
                        nutritionTarget.getBmr()
                )
                .tdee(
                        nutritionTarget.getTdee()
                )
                .targetCalories(
                        nutritionTarget
                                .getTargetCalories()
                )
                .proteinGrams(
                        nutritionTarget
                                .getProteinGrams()
                )
                .carbsGrams(
                        nutritionTarget
                                .getCarbsGrams()
                )
                .fatsGrams(
                        nutritionTarget
                                .getFatsGrams()
                )
                .waterLiters(
                        nutritionTarget
                                .getWaterLiters()
                )
                .calculatedAt(
                        nutritionTarget
                                .getCalculatedAt()
                )
                .build();
    }
}