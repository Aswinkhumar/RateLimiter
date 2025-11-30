package com.aswinkhumar.rateLimiter.service.impl;

import com.aswinkhumar.rateLimiter.service.RateLimitType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Transaction;

@Service("LeakyBucketRateLimiter")
public class LeakyBucketRateLimiter implements RateLimitType {

    private static final int BucketCapacity = 5;
    private static final double leakRate = 0.2;

    @Autowired
    private JedisPool jedisPool;

    @Override
    public boolean isAllowed(String clientId) {

        System.out.println("Inside LeakyBucketRateLimiter");

        String keyLastLeak = "rate_limit_last_leak:" + clientId;
        String keyLeakCount = "rate_limit_leak_count:" + clientId;

        long currentTime = System.currentTimeMillis();

        try (Jedis jedis = jedisPool.getResource()) {
            Transaction transaction = jedis.multi();
            transaction.get(keyLastLeak);
            transaction.get(keyLeakCount);
            var result = transaction.exec();

            long lastLeakTime = result.get(0) != null ? Long.parseLong((String) result.get(0)) : currentTime;
            int requestCount = result.get(1) != null ? Integer.parseInt((String) result.get(1)) : 0;

            long elapsedTimeMs = currentTime - lastLeakTime;
            double elapsedTimeSec = elapsedTimeMs / 1000.0;
            int requestToLeak = (int) ((int) elapsedTimeSec * leakRate);
            requestCount = Math.max(0, requestCount - requestToLeak);

            boolean isAllowed = requestCount < BucketCapacity;

            if (isAllowed) {
                requestCount++;
            }

            transaction = jedis.multi();
            transaction.set(keyLastLeak, String.valueOf(currentTime));
            transaction.set(keyLeakCount, String.valueOf(requestCount));
            transaction.exec();

            return isAllowed;
        }

    }
}
