package com.ffl.backend.infrastructure.security;

import com.ffl.backend.shared.constant.SecurityConstants;

public final class JwtTokenExtractor {

    private JwtTokenExtractor() {
    }

    public static String extract(String header) {

        if (header == null ||
                !header.startsWith(SecurityConstants.BEARER_PREFIX)) {

            return null;
        }

        return header.substring(
                SecurityConstants.BEARER_PREFIX.length()
        );
    }

}