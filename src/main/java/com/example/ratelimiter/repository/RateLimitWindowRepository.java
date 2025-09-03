package com.example.ratelimiter.repository;

import com.example.ratelimiter.entity.RateLimitWindow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface RateLimitWindowRepository extends JpaRepository<RateLimitWindow, Long> {
    List<RateLimitWindow> findByApiKeyIdAndWindowTypeAndWindowStartAfter(Long apiKeyId, String windowType, LocalDateTime after);
}
