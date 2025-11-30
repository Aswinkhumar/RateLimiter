package com.aswinkhumar.rateLimiter.Factory;

import com.aswinkhumar.rateLimiter.service.RateLimitType;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RateLimiterFactory {

    private final Map<String, RateLimitType> rateLimitTypeMap;

    public RateLimiterFactory(Map<String, RateLimitType> rateLimitTypeMap){
        this.rateLimitTypeMap = rateLimitTypeMap;
    }

    public RateLimitType get(String type){
        return rateLimitTypeMap.get(type);
    }
}
