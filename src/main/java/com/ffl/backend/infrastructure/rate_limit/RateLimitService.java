package com.ffl.backend.infrastructure.rate_limit;

import com.ffl.backend.shared.exception.TooManyRequestsException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final StringRedisTemplate redisTemplate;

    public void validateRateLimit(
            String key,
            int maxRequests,
            Duration window
    ) {

        Long currentCount =
                redisTemplate.opsForValue()
                        .increment(key);

        if (currentCount != null
                && currentCount == 1) {

            redisTemplate.expire(
                    key,
                    window
            );
        }

        if (currentCount != null
                && currentCount > maxRequests) {

            throw new TooManyRequestsException(
                    "Too many requests. Please try again later."
            );
        }
    }

    public void incrementFailedLoginAttempts(
            String email
    ) {

        String key =
                "login_fail:" + email;

        Long attempts =
                redisTemplate.opsForValue()
                        .increment(key);

        if (attempts != null
                && attempts == 1) {

            redisTemplate.expire(
                    key,
                    Duration.ofMinutes(15)
            );
        }
    }

    public void validateLoginLock(
            String email
    ) {

        String key =
                "login_fail:" + email;

        String value =
                redisTemplate.opsForValue()
                        .get(key);

        if (value == null) {
            return;
        }

        int attempts =
                Integer.parseInt(value);

        if (attempts >= 5) {

            throw new TooManyRequestsException(
                    "Account temporarily locked due to multiple failed login attempts"
            );
        }
    }

    public void clearFailedLoginAttempts(
            String email
    ) {

        redisTemplate.delete(
                "login_fail:" + email
        );
    }
}