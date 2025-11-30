package com.aswinkhumar.rateLimiter.service.impl;

import com.aswinkhumar.rateLimiter.service.RateLimitType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Transaction;

import java.util.UUID;

@Service("SlidingWindowRateLimiter")
public class SlidingWindowRateLimiter implements RateLimitType {

    @Autowired
    private JedisPool jedisPool;
    private static final int limit = 5;
    private static final int windowSizeInSeconds = 60;

    public boolean isAllowed(String clientId) {
        String key = "rate_limiter:" + clientId;
        String keyField = UUID.randomUUID().toString();

        try (Jedis jedis = jedisPool.getResource()) {
            long count = jedis.hlen(key);
            boolean isAllowed = count <= limit;

            if (isAllowed) {
                Transaction transaction = jedis.multi();
                transaction.hset(key, keyField, "");
                transaction.hexpire(key, windowSizeInSeconds, keyField);
                transaction.exec();
            }

            return isAllowed;
        }

    }

}
