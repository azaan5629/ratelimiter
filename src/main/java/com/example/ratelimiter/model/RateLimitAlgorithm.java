package com.example.ratelimiter.model;

public enum RateLimitAlgorithm {
    SLIDING_WINDOW,
    FIXED_WINDOW,
    TOKEN_BUCKET,
    LEAKY_BUCKET
}