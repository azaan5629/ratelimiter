package com.example.ratelimiter.repository;

import com.example.ratelimiter.entity.RequestLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface RequestLogRepository extends JpaRepository<RequestLog, Long> {
    List<RequestLog> findByApiKeyId(Long apiKeyId);
    List<RequestLog> findByWasAllowedFalseOrderByTimestampDesc();
    int deleteByTimestampBefore(LocalDateTime cutoff);
}
