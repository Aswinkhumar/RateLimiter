package com.aswinkhumar.rateLimiter.resource;

import com.aswinkhumar.rateLimiter.annotation.RateLimit;
import lombok.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RateLimitResource {

    @RateLimit
    @GetMapping("/getData")
    public ResponseEntity<String> getData(@RequestParam("Client_id") @NonNull String clientId) {
        return ResponseEntity.status(HttpStatus.OK).body("Welcome to rateLimiter!");
    }
}
