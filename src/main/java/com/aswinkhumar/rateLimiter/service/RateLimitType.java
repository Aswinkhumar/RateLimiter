package com.aswinkhumar.rateLimiter.service;

public interface RateLimitType {
    public boolean isAllowed(String clientId);
}