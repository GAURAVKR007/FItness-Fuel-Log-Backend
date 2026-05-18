package com.ffl.backend.nutrition.application.service;

import com.ffl.backend.users.domain.entity.UserProfile;
import com.ffl.backend.users.domain.enums.ActivityLevel;
import com.ffl.backend.users.domain.enums.Gender;
import com.ffl.backend.users.domain.enums.GoalType;
import com.ffl.backend.users.domain.enums.BmiCategory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

@Service
public class NutritionCalculationService {

    /*
     * Centralized constants.
     */

    private static final double
            PROTEIN_MULTIPLIER = 2.0;

    private static final double
            FAT_PERCENTAGE = 0.25;

    private static final double
            WATER_ML_PER_KG = 35.0;

    private static final int
            FAT_LOSS_DEFICIT = 450;

    private static final int
            MUSCLE_GAIN_SURPLUS = 250;

    private static final int
            RECOMPOSITION_DEFICIT = 150;

    /*
     * Deterministic rounding helpers.
     */

    private int round(
            double value
    ) {

        return BigDecimal.valueOf(value)
                .setScale(
                        0,
                        RoundingMode.HALF_UP
                )
                .intValue();
    }

    private int roundToNearestTen(
            int value
    ) {

        return ((value + 5) / 10) * 10;
    }

    private int roundToNearestFive(
            int value
    ) {

        return ((value + 2) / 5) * 5;
    }

    /*
     * Mifflin-St Jeor Equation
     */

    public Integer calculateBmr(
            UserProfile userProfile
    ) {

        int age = Period.between(
                userProfile.getBirthDate(),
                LocalDate.now()
        ).getYears();

        double weightKg =
                userProfile.getCurrentWeightKg();

        double heightCm =
                userProfile.getHeightCm();

        double bmr;

        if (userProfile.getGender()
                == Gender.MALE) {

            bmr =
                    (10 * weightKg)
                            + (6.25 * heightCm)
                            - (5 * age)
                            + 5;

        } else {

            bmr =
                    (10 * weightKg)
                            + (6.25 * heightCm)
                            - (5 * age)
                            - 161;
        }

        return round(
                bmr
        );
    }

    /*
     * Conservative activity multipliers.
     */

    public Integer calculateTdee(
            Integer bmr,
            ActivityLevel activityLevel
    ) {

        double multiplier =
                switch (activityLevel) {

                    case MOSTLY_INACTIVE -> 1.30;

                    case LIGHTLY_ACTIVE -> 1.50;

                    case ACTIVE -> 1.70;

                    case VERY_ACTIVE -> 1.90;
                };

        return roundToNearestTen(
                round(
                        bmr * multiplier
                )
        );
    }

    /*
     * Goal calorie adjustments.
     */

    public Integer calculateTargetCalories(
            Integer tdee,
            GoalType goalType
    ) {

        return switch (goalType) {

            case FAT_LOSS ->
                    roundToNearestTen(
                            tdee - FAT_LOSS_DEFICIT
                    );

            case MUSCLE_GAIN ->
                    roundToNearestTen(
                            tdee + MUSCLE_GAIN_SURPLUS
                    );

            case MAINTENANCE ->
                    roundToNearestTen(
                            tdee
                    );

            case RECOMPOSITION ->
                    roundToNearestTen(
                            tdee - RECOMPOSITION_DEFICIT
                    );
        };
    }

    /*
     * Protein based on goal weight.
     */

    public Integer calculateProteinGrams(
            UserProfile userProfile
    ) {

        double protein =
                userProfile.getGoalWeightKg()
                        * PROTEIN_MULTIPLIER;

        return roundToNearestFive(
                round(
                        protein
                )
        );
    }

    /*
     * Fats = 25% calories.
     */

    public Integer calculateFatsGrams(
            Integer targetCalories
    ) {

        double fatsCalories =
                targetCalories
                        * FAT_PERCENTAGE;

        double fatsGrams =
                fatsCalories / 9;

        return roundToNearestFive(
                round(
                        fatsGrams
                )
        );
    }

    /*
     * Remaining calories allocated to carbs.
     */

    public Integer calculateCarbsGrams(
            Integer targetCalories,
            Integer proteinGrams,
            Integer fatsGrams
    ) {

        int proteinCalories =
                proteinGrams * 4;

        int fatsCalories =
                fatsGrams * 9;

        int remainingCalories =
                targetCalories
                        - proteinCalories
                        - fatsCalories;

        int carbs =
                remainingCalories / 4;

        return roundToNearestFive(
                Math.max(
                        carbs,
                        0
                )
        );
    }

    /*
     * Hydration estimate.
     */

    public BigDecimal calculateWaterLiters(
            UserProfile userProfile
    ) {

        double waterMl =
                userProfile.getCurrentWeightKg()
                        * WATER_ML_PER_KG;

        double liters =
                waterMl / 1000;

        return BigDecimal.valueOf(
                        liters
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

    public BigDecimal calculateBmi(
            UserProfile userProfile
    ) {

        double heightMeters =
                userProfile.getHeightCm() / 100.0;

        double bmi =
                userProfile.getCurrentWeightKg()
                        / (
                        heightMeters
                                * heightMeters
                );

        return BigDecimal.valueOf(
                        bmi
                )
                .setScale(
                        1,
                        RoundingMode.HALF_UP
                );
    }

    public BmiCategory calculateBmiCategory(
            BigDecimal bmi
    ) {

        double bmiValue =
                bmi.doubleValue();

        if (bmiValue < 18.5) {

            return BmiCategory.UNDERWEIGHT;
        }

        if (bmiValue < 25.0) {

            return BmiCategory.HEALTHY;
        }

        if (bmiValue < 30.0) {

            return BmiCategory.OVERWEIGHT;
        }

        return BmiCategory.OBESE;
    }
}