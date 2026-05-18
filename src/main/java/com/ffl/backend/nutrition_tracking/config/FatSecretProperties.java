package com.ffl.backend.nutrition_tracking.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "fatsecret")
public class FatSecretProperties {

    private String clientId;

    private String clientSecret;
}