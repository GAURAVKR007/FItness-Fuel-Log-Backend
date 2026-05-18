package com.ffl.backend.nutrition_tracking.client;

import com.ffl.backend.nutrition_tracking.config.FatSecretProperties;
import com.ffl.backend.nutrition_tracking.dto.response.FatSecretTokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public class FatSecretAuthClient {

    private static final String
            TOKEN_URL =
            "https://oauth.fatsecret.com/connect/token";

    private final FatSecretProperties
            fatSecretProperties;

    private final RestTemplate
            restTemplate = new RestTemplate();

    public String getAccessToken() {

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED
        );

        String credentials =
                fatSecretProperties.getClientId()
                        + ":"
                        + fatSecretProperties.getClientSecret();

        String encodedCredentials =
                Base64.getEncoder()
                        .encodeToString(
                                credentials.getBytes(
                                        StandardCharsets.UTF_8
                                )
                        );

        headers.set(
                HttpHeaders.AUTHORIZATION,
                "Basic " + encodedCredentials
        );

        MultiValueMap<String, String>
                body =
                new LinkedMultiValueMap<>();

        body.add(
                "grant_type",
                "client_credentials"
        );

        HttpEntity<
                MultiValueMap<String, String>
                > request =
                new HttpEntity<>(
                        body,
                        headers
                );

        ResponseEntity<FatSecretTokenResponse>
                response =
                restTemplate.exchange(
                        TOKEN_URL,
                        HttpMethod.POST,
                        request,
                        FatSecretTokenResponse.class
                );

        FatSecretTokenResponse token =
                response.getBody();

        if (token == null) {

            throw new RuntimeException(
                    "Failed to retrieve FatSecret access token"
            );
        }

        return token.getAccessToken();
    }
}