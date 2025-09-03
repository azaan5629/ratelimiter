package com.example.ratelimiter.ratelimit;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A simple sliding window rate limiter implementation.
 * This example stores request timestamps in memory per key.
 * In production, replace with a distributed, efficient store.
 */
@Component("slidingWindowStrategy")
public class SlidingWindowStrategy implements RateLimitingStrategy {

    // In-memory map of apiKey+endpoint+ip to list of request timestamps (milliseconds)
    private final Map<String, List<Long>> requestTimestamps = new ConcurrentHashMap<>();

    // Define rate limit window size (ms), e.g., 60000 ms = 1 minute
    private static final long WINDOW_SIZE_MS = 60_000;

    // Define max requests per window - for demo, fixed limit; replace with API key config as needed
    private static final int MAX_REQUESTS_PER_WINDOW = 1000;

    @Override
    public synchronized boolean isAllowed(String apiKey, String endpoint, String ipAddress) {
        String key = apiKey + ":" + endpoint + ":" + ipAddress;
        long now = Instant.now().toEpochMilli();

        // Cleanup old timestamps older than window size
        List<Long> timestamps = requestTimestamps.getOrDefault(key, new ArrayList<>());
        timestamps.removeIf(timestamp -> timestamp <= now - WINDOW_SIZE_MS);

        if (timestamps.size() >= MAX_REQUESTS_PER_WINDOW) {
            // Rate limit exceeded
            return false;
        } else {
            // Add current timestamp and allow
            timestamps.add(now);
            requestTimestamps.put(key, timestamps);
            return true;
        }
    }
}
