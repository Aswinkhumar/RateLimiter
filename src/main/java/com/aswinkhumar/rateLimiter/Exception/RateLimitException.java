package com.aswinkhumar.rateLimiter.Exception;

public class RateLimitException extends RuntimeException{
    public RateLimitException(String message) {
        super(message);
    }
}
