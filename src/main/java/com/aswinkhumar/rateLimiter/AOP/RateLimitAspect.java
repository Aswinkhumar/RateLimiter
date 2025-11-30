package com.aswinkhumar.rateLimiter.AOP;

import com.aswinkhumar.rateLimiter.Exception.RateLimitException;
import com.aswinkhumar.rateLimiter.Factory.RateLimiterFactory;
import com.aswinkhumar.rateLimiter.service.RateLimitType;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Around;

@Component
@Aspect
public class RateLimitAspect {

    private final RateLimiterFactory rateLimiterFactory;

    @Autowired
    private HttpServletRequest request;

    public RateLimitAspect(@Autowired RateLimiterFactory rateLimiterFactory) {
        this.rateLimiterFactory = rateLimiterFactory;
    }

    @Around("@annotation(com.aswinkhumar.rateLimiter.annotation.RateLimit)")
    public Object rateLimit(ProceedingJoinPoint joinPoint) throws Throwable {

        System.out.println("Inside rateLimit!");

        String clientId = request.getParameter("Client_id");
        if (clientId == null || clientId.isEmpty()) {
            throw new RateLimitException("Client ID is required for rate limiting");
        }

        RateLimitType rateLimiter = rateLimiterFactory.get("LeakyBucketRateLimiter"); // Hardcoded as of now.

        boolean allowed = rateLimiter.isAllowed(clientId);
        if (!allowed) {
            throw new RateLimitException("Rate limit exceeded");
        }

        return joinPoint.proceed();
    }
}
