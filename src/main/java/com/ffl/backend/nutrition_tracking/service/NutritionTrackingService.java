package com.ffl.backend.nutrition_tracking.service;

import com.ffl.backend.nutrition_tracking.client.FatSecretFoodClient;
import com.ffl.backend.nutrition_tracking.dto.response.FatSecretFoodSearchResponse;
import com.ffl.backend.nutrition_tracking.dto.response.FoodNutrientsResponse;
import com.ffl.backend.nutrition_tracking.dto.response.FoodSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class NutritionTrackingService {

    private final FatSecretFoodClient
            fatSecretFoodClient;

    public List<FoodSearchResponse> searchFoods(
            String query
    ) {

        FatSecretFoodSearchResponse response =
                fatSecretFoodClient.searchFoods(
                        query
                );

        if (response == null
                || response.getFoods() == null
                || response.getFoods().getFood() == null) {

            return Collections.emptyList();
        }

        String normalizedQuery =
                query.toLowerCase().trim();

        return response.getFoods()
                .getFood()
                .stream()

                .sorted(
                        Comparator.comparingInt(
                                food -> getSearchPriority(
                                        food.getFoodName(),
                                        normalizedQuery
                                )
                        )
                )

                .limit(10)

                .map(food -> {

                    String description =
                            food.getFoodDescription();

                    return FoodSearchResponse
                            .builder()
                            .foodId(
                                    food.getFoodId()
                            )
                            .foodName(
                                    food.getFoodName()
                            )
                            .nutrients(
                                    extractNutrients(
                                            description
                                    )
                            )
                            .servingDescription(
                                    extractServingDescription(
                                            description
                                    )
                            )
                            .build();
                })
                .toList();
    }

    private int getSearchPriority(
            String foodName,
            String query
    ) {

        String normalizedFoodName =
                foodName.toLowerCase();

        if (normalizedFoodName.equals(query)) {

            return 1;
        }

        if (normalizedFoodName.startsWith(query)) {

            return 2;
        }

        if (normalizedFoodName.contains(query)) {

            return 3;
        }

        return 4;
    }

    private FoodNutrientsResponse extractNutrients(
            String description
    ) {

        try {

            Integer calories =
                    extractInteger(
                            description,
                            "Calories: (\\d+)"
                    );

            Double fats =
                    extractDouble(
                            description,
                            "Fat: ([\\d.]+)"
                    );

            Double carbs =
                    extractDouble(
                            description,
                            "Carbs: ([\\d.]+)"
                    );

            Double protein =
                    extractDouble(
                            description,
                            "Protein: ([\\d.]+)"
                    );

            return FoodNutrientsResponse
                    .builder()
                    .calories(
                            calories
                    )
                    .protein(
                            protein
                    )
                    .carbs(
                            carbs
                    )
                    .fats(
                            fats
                    )
                    .build();

        } catch (Exception ignored) {

            return null;
        }
    }

    private Integer extractInteger(
            String text,
            String regex
    ) {

        Pattern pattern =
                Pattern.compile(
                        regex
                );

        Matcher matcher =
                pattern.matcher(
                        text
                );

        if (matcher.find()) {

            return Integer.parseInt(
                    matcher.group(1)
            );
        }

        return null;
    }

    private Double extractDouble(
            String text,
            String regex
    ) {

        Pattern pattern =
                Pattern.compile(
                        regex
                );

        Matcher matcher =
                pattern.matcher(
                        text
                );

        if (matcher.find()) {

            return Double.parseDouble(
                    matcher.group(1)
            );
        }

        return null;
    }

    private String extractServingDescription(
            String description
    ) {

        try {

            String cleaned =
                    description.split("\\|")[0]
                            .trim();

            return cleaned.replaceAll(
                    "- Calories:.*",
                    ""
            ).trim();

        } catch (Exception ignored) {

            return description;
        }
    }
}