package com.example.ratelimiter.ratelimit;

import com.example.ratelimiter.model.RateLimitAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RateLimitingStrategyFactory {

    @Autowired
    private SlidingWindowStrategy slidingWindowStrategy;

    @Autowired
    private FixedWindowStrategy fixedWindowStrategy;

    // Add other strategies here as you implement them

    public RateLimitingStrategy getStrategy(RateLimitAlgorithm algorithm) {
        if (algorithm == null) {
            algorithm = RateLimitAlgorithm.SLIDING_WINDOW;  // default
        }
        switch (algorithm) {
            case FIXED_WINDOW:
                return fixedWindowStrategy;
            case SLIDING_WINDOW:
            default:
                return slidingWindowStrategy;
        }
    }
}
