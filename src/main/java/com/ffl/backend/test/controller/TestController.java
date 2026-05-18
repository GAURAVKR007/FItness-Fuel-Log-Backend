package com.ffl.backend.test.controller;

import com.ffl.backend.infrastructure.security.SecurityUtils;
import com.ffl.backend.shared.security.UserPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Objects;

@RestController
public class TestController {

    @GetMapping("/api/v1/test/me")
    public Map<String, Object> me() {

        UserPrincipal user =
                Objects.requireNonNull(
                        SecurityUtils.getCurrentUser()
                );

        return Map.of(
                "userId",
                user.getUserId()
        );
    }
}