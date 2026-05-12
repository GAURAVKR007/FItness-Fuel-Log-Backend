package com.ffl.backend.test.controller;

import com.ffl.backend.shared.annotation.CurrentUser;
import com.ffl.backend.shared.security.UserPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/v1/test/me")
    public String me(
            @CurrentUser UserPrincipal user
    ) {

        return "Authenticated User ID: " + user.getUserId();
    }
}