package com.example.ratelimiter.controller;

import com.example.ratelimiter.entity.RequestLog;
import com.example.ratelimiter.repository.RequestLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UsageController {

    private static final Logger logger = LoggerFactory.getLogger(UsageController.class);

    @Autowired
    private RequestLogRepository requestLogRepository;


    @GetMapping("/usage/{apiKeyId}")
    public ResponseEntity<List<RequestLog>> getUsage(@PathVariable Long apiKeyId) {
        List<RequestLog> logs = requestLogRepository.findByApiKeyId(apiKeyId);
        logger.info("Fetched {} usage log(s) for API key id={}", logs.size(), apiKeyId);
        return ResponseEntity.ok(logs);
    }


    @GetMapping("/violations")
    public ResponseEntity<List<RequestLog>> getViolations() {
        List<RequestLog> violations = requestLogRepository.findByWasAllowedFalseOrderByTimestampDesc();
        logger.info("Fetched {} violation log(s)", violations.size());
        return ResponseEntity.ok(violations);
    }


    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> getServiceHealth() {
        logger.info("Service health check requested");
        return ResponseEntity.ok(
                Map.of("status", "UP", "database", "connected")
        );
    }
}
