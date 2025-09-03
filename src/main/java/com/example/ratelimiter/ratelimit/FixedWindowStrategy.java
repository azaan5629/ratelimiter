package com.example.ratelimiter.ratelimit;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple fixed window rate limiting strategy.
 * Counts number of requests within fixed time windows.
 */
@Component("fixedWindowStrategy")
public class FixedWindowStrategy implements RateLimitingStrategy {

    // Map to store counts per key and window start timestamp
    private final Map<String, CountWindow> counters = new ConcurrentHashMap<>();

    // Window size in milliseconds (e.g., 1 minute)
    private static final long WINDOW_SIZE_MS = 60_000;

    // Example max requests per window; replace with dynamic config as needed
    private static final int MAX_REQUESTS_PER_WINDOW = 1000;

    @Override
    public synchronized boolean isAllowed(String apiKey, String endpoint, String ipAddress) {
        String key = apiKey + ":" + endpoint + ":" + ipAddress;

        long now = Instant.now().toEpochMilli();
        long windowStart = now - (now % WINDOW_SIZE_MS);

        CountWindow window = counters.getOrDefault(key, new CountWindow(windowStart, 0));

        if (window.windowStart != windowStart) {
            // New window: reset count
            window.windowStart = windowStart;
            window.count = 0;
        }

        if (window.count >= MAX_REQUESTS_PER_WINDOW) {
            return false; // Rate limit exceeded
        } else {
            window.count++;
            counters.put(key, window);
            return true;
        }
    }

    // Helper class to hold count and window start
    private static class CountWindow {
        long windowStart;
        int count;

        CountWindow(long windowStart, int count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
