package com.aswinkhumar.rateLimiter.service.impl;

import com.aswinkhumar.rateLimiter.service.RateLimitType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Transaction;

@Service("TokenBucketRateLimiter")
public class TokenBucketRateLimiter implements RateLimitType {

    private static final int bucketCapacity = 5;
    private static final double refillRateInMs = 0.2;

    @Autowired
    private JedisPool jedisPool;

    @Override
    public boolean isAllowed(String clientId) {
        System.out.println("Inside TokenBucketRateLimiter");

        String keyTokenCount = "rate_limit_token_count:" + clientId;
        String keyLastRefill = "rate_limit_last_refill" + clientId;

        // Current time stamp
        long currentTime = System.currentTimeMillis();

        // Get existing data from Redis for this client_id
        try (Jedis jedis = jedisPool.getResource()) {
            // Get existing data from Redis for this client_id
            Transaction transaction = jedis.multi();
            transaction.get(keyLastRefill);
            transaction.get(keyTokenCount);
            var result = transaction.exec();

            // Collect the data from result
            long lastRefillTime = result.get(0) != null ? Long.parseLong((String) result.get(0)) : currentTime;
            int tokenCount = result.get(1) != null ? Integer.parseInt((String) result.get(1)) : bucketCapacity;

            // Calculate the token to be refilled
            long elapsedTimeMs = currentTime - lastRefillTime;
            double elapsedTimeSec = elapsedTimeMs / 1000.0;
            int tokensToAdd = (int) ((int) elapsedTimeSec * refillRateInMs);
            tokenCount = Math.min(bucketCapacity, tokensToAdd + tokenCount);

            boolean isAllowed = tokenCount > 0;

            if (isAllowed) {
                tokenCount--; // consuming one token
            }

            // updating data for this client_id
            transaction = jedis.multi();
            transaction.set(keyLastRefill, String.valueOf(currentTime));
            transaction.set(keyTokenCount, String.valueOf(tokenCount));
            transaction.exec();

            return isAllowed;
        }

    }
}
