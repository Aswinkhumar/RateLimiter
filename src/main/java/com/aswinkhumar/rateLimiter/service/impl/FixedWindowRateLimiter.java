package com.aswinkhumar.rateLimiter.service.impl;

import com.aswinkhumar.rateLimiter.service.RateLimitType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service("FixedWindowRateLimiter")
public class FixedWindowRateLimiter implements RateLimitType {

    private static final int limit = 5;
    private static final int durationInSeconds = 60;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public boolean isAllowed(String clientId) {
        String key = "rate_limiter:" + clientId;
        Long currentCount = redisTemplate.opsForValue().increment(key);

        if (currentCount == 1) {
            redisTemplate.expire(key, java.time.Duration.ofSeconds(durationInSeconds));
        }

        return currentCount <= limit;
    }
}
