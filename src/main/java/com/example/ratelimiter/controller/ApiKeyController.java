package com.example.ratelimiter.controller;

import com.example.ratelimiter.entity.APIKey;
import com.example.ratelimiter.model.RateLimitAlgorithm;
import com.example.ratelimiter.repository.APIKeyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/keys")
public class ApiKeyController {

    private static final Logger logger = LoggerFactory.getLogger(ApiKeyController.class);

    @Autowired
    private APIKeyRepository apiKeyRepository;


    @PostMapping
    public ResponseEntity<APIKey> createApiKey(@RequestBody APIKey apiKey) {
        apiKey.setKeyValue(UUID.randomUUID().toString());
        apiKey.setCreatedAt(LocalDateTime.now());
        apiKey.setIsActive(true);
        if (apiKey.getRateLimitAlgorithm() == null) {
            apiKey.setRateLimitAlgorithm(RateLimitAlgorithm.SLIDING_WINDOW); // default algorithm
        }
        APIKey savedKey = apiKeyRepository.save(apiKey);
        logger.info("Created new API key for app '{}', keyValue='{}', algorithm='{}'",
                savedKey.getAppName(), savedKey.getKeyValue(), savedKey.getRateLimitAlgorithm());
        return ResponseEntity.ok(savedKey);
    }


    @GetMapping
    public ResponseEntity<List<APIKey>> getAllKeys() {
        List<APIKey> keys = apiKeyRepository.findAll();
        logger.info("Retrieved {} API key(s)", keys.size());
        return ResponseEntity.ok(keys);
    }


    @PutMapping("/{id}")
    public ResponseEntity<APIKey> updateApiKey(@PathVariable Long id, @RequestBody APIKey update) {
        return apiKeyRepository.findById(id).map(apiKey -> {
            apiKey.setRateLimitPerMinute(update.getRateLimitPerMinute());
            apiKey.setDailyQuota(update.getDailyQuota());
            apiKey.setIsActive(update.getIsActive());
            if (update.getRateLimitAlgorithm() != null) {
                apiKey.setRateLimitAlgorithm(update.getRateLimitAlgorithm());
            }
            APIKey updated = apiKeyRepository.save(apiKey);
            logger.info("Updated API key id={}, keyValue='{}', algorithm='{}'",
                    updated.getId(), updated.getKeyValue(), updated.getRateLimitAlgorithm());
            return ResponseEntity.ok(updated);
        }).orElseGet(() -> {
            logger.info("API key id={} not found for update", id);
            return ResponseEntity.notFound().build();
        });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApiKey(@PathVariable Long id) {
        if (apiKeyRepository.existsById(id)) {
            apiKeyRepository.deleteById(id);
            logger.info("Deleted API key id={}", id);
            return ResponseEntity.noContent().build();
        }
        logger.info("API key id={} not found for deletion", id);
        return ResponseEntity.notFound().build();
    }
}
