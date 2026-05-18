package com.ffl.backend.nutrition_tracking.client;

import com.ffl.backend.nutrition_tracking.dto.response.FatSecretFoodSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class FatSecretFoodClient {

    private static final String
            SEARCH_URL =
            "https://platform.fatsecret.com/rest/server.api"
                    + "?method=foods.search"
                    + "&search_expression={query}"
                    + "&format=json";

    private final FatSecretAuthClient
            fatSecretAuthClient;

    private final RestTemplate
            restTemplate = new RestTemplate();

    public FatSecretFoodSearchResponse searchFoods(
            String query
    ) {

        HttpHeaders headers =
                new HttpHeaders();

        headers.setBearerAuth(
                fatSecretAuthClient.getAccessToken()
        );

        HttpEntity<Void> request =
                new HttpEntity<>(
                        headers
                );

        ResponseEntity<FatSecretFoodSearchResponse>
                response =
                restTemplate.exchange(
                        SEARCH_URL,
                        HttpMethod.GET,
                        request,
                        FatSecretFoodSearchResponse.class,
                        query
                );

        return response.getBody();
    }
}