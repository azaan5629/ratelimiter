package com.example.ratelimiter.entity;

import com.example.ratelimiter.model.RateLimitAlgorithm;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "api_keys")
@Data
public class APIKey {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String keyValue;

    private String appName;

    private Integer rateLimitPerMinute;

    private Integer dailyQuota;

    private Boolean isActive = true;

    private LocalDateTime createdAt = LocalDateTime.now();

    @Setter
    @Getter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RateLimitAlgorithm rateLimitAlgorithm = RateLimitAlgorithm.SLIDING_WINDOW; // Default algorithm

}
