package com.example.ratelimiter.ratelimit;

public interface RateLimitingStrategy {
    boolean isAllowed(String apiKey, String endpoint, String ipAddress);
}
