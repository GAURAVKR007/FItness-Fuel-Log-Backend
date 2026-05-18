package com.ffl.backend.nutrition_tracking.controller;

import com.ffl.backend.nutrition_tracking.client.FatSecretAuthClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class FatSecretTestController {

    private final FatSecretAuthClient
            fatSecretAuthClient;

    @GetMapping("/api/v1/test/fatsecret-token")
    public String testToken() {

        return fatSecretAuthClient
                .getAccessToken();
    }
}