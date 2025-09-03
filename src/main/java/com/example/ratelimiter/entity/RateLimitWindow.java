package com.example.ratelimiter.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "rate_limit_windows")
@Data
public class RateLimitWindow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "api_key_id", nullable = false)
    private Long apiKeyId;

    @Column(name = "window_start", nullable = false)
    private LocalDateTime windowStart;

    @Column(name = "requests_count", nullable = false)
    private Integer requestsCount;

    @Column(name = "window_type", nullable = false)
    private String windowType;
}
