package com.ffl.backend.infrastructure.cache;

public final class CacheUtils {

    private CacheUtils() {
    }

    public static String buildUserKey(
            String prefix,
            Object userId
    ) {

        return prefix + userId;
    }

}