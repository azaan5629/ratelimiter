package com.example.ratelimiter.controller;

import com.example.ratelimiter.service.RateLimitingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class RateLimitController {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitController.class);

    @Autowired
    private RateLimitingService rateLimitingService;

    @PostMapping("/check-limit")
    public ResponseEntity<Map<String, Object>> checkLimit(@RequestParam String apiKey,
                                                          @RequestParam String endpoint,
                                                          @RequestParam String ip) {
        boolean allowed = rateLimitingService.isRequestAllowed(apiKey, endpoint, ip);
        logger.info("Checked rate limit: apiKey='{}', endpoint='{}', ip='{}', allowed={}",
                apiKey, endpoint, ip, allowed);
        return ResponseEntity.ok(Map.of("allowed", allowed));
    }

    @PostMapping("/record-request")
    public ResponseEntity<String> recordRequest(@RequestParam String apiKey,
                                                @RequestParam String endpoint,
                                                @RequestParam String ip,
                                                @RequestParam Boolean wasAllowed) {
        rateLimitingService.recordRequest(apiKey, endpoint, ip, wasAllowed);
        logger.info("Recorded request: apiKey='{}', endpoint='{}', ip='{}', wasAllowed={}",
                apiKey, endpoint, ip, wasAllowed);
        return ResponseEntity.ok("Recorded");
    }
}
