package com.ffl.backend.shared.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class UserPrincipal {

    private UUID userId;

    private String email;

}