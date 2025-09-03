package com.example.ratelimiter.service;

import com.example.ratelimiter.entity.APIKey;
import com.example.ratelimiter.entity.RequestLog;
import com.example.ratelimiter.model.RateLimitAlgorithm;
import com.example.ratelimiter.ratelimit.RateLimitingStrategy;
import com.example.ratelimiter.ratelimit.RateLimitingStrategyFactory;
import com.example.ratelimiter.repository.APIKeyRepository;
import com.example.ratelimiter.repository.BlockedIpRepository;
import com.example.ratelimiter.repository.RequestLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Service
public class RateLimitingService {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitingService.class);

    @Autowired
    private APIKeyRepository apiKeyRepository;

    @Autowired
    private RequestLogRepository requestLogRepository;

    @Autowired
    private BlockedIpRepository blockedIpRepository;

    @Autowired
    private RateLimitingStrategyFactory strategyFactory;

    public boolean isRequestAllowed(String apiKeyValue, String endpoint, String ipAddress) {
        if (isIpBlocked(ipAddress)) {
            logger.info("Request denied: IP blocked. ip='{}', endpoint='{}', apiKey='{}'", ipAddress, endpoint, apiKeyValue);
            recordRequest(apiKeyValue, endpoint, ipAddress, false);
            return false;
        }

        Optional<APIKey> apiKeyOpt = apiKeyRepository.findByKeyValue(apiKeyValue);
        if (apiKeyOpt.isEmpty() || !Boolean.TRUE.equals(apiKeyOpt.get().getIsActive())) {
            logger.info("Request denied: API key invalid or inactive. apiKey='{}', endpoint='{}', ip='{}'", apiKeyValue, endpoint, ipAddress);
            recordRequest(apiKeyValue, endpoint, ipAddress, false);
            return false;
        }

        APIKey apiKey = apiKeyOpt.get();

        if (isDailyQuotaExceeded(apiKey)) {
            logger.info("Request denied: daily quota exceeded. apiKey='{}', endpoint='{}', ip='{}', dailyQuota={}", apiKeyValue, endpoint, ipAddress, apiKey.getDailyQuota());
            recordRequest(apiKeyValue, endpoint, ipAddress, false);
            return false;
        }

        // New explicit rate per minute check
        if (isRateLimitPerMinuteExceeded(apiKey)) {
            logger.info("Request denied: rate per minute exceeded. apiKey='{}', rateLimitPerMinute={}", apiKeyValue, apiKey.getRateLimitPerMinute());
            recordRequest(apiKeyValue, endpoint, ipAddress, false);
            return false;
        }

        RateLimitAlgorithm algorithm = apiKey.getRateLimitAlgorithm();
        RateLimitingStrategy strategy = strategyFactory.getStrategy(algorithm);
        boolean allowed = strategy.isAllowed(apiKeyValue, endpoint, ipAddress);

        logger.info("Request check: apiKey='{}', endpoint='{}', ip='{}', algorithm='{}', allowed={}", apiKeyValue, endpoint, ipAddress, algorithm, allowed);

        recordRequest(apiKeyValue, endpoint, ipAddress, allowed);
        return allowed;
    }


    private boolean isRateLimitPerMinuteExceeded(APIKey apiKey) {
        LocalDateTime oneMinuteAgo = LocalDateTime.now().minusMinutes(1);
        long recentAllowedCount = requestLogRepository.findByApiKeyId(apiKey.getId()).stream()
                .filter(log -> log.getWasAllowed() && log.getTimestamp().isAfter(oneMinuteAgo))
                .count();

        return recentAllowedCount >= apiKey.getRateLimitPerMinute();
    }


    private boolean isIpBlocked(String ipAddress) {
        boolean blocked = blockedIpRepository.findByIpAddress(ipAddress)
                .map(blockedIp -> blockedIp.getBlockedUntil().isAfter(LocalDateTime.now()))
                .orElse(false);
        if (blocked) {
            logger.info("IP '{}' is currently blocked", ipAddress);
        }
        return blocked;
    }

    private boolean isDailyQuotaExceeded(APIKey apiKey) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDateTime startOfDay = today.atStartOfDay();
        long allowedRequestCount = requestLogRepository.findByApiKeyId(apiKey.getId())
                .stream()
                .filter(log -> log.getTimestamp().isAfter(startOfDay) && log.getWasAllowed())
                .count();

        boolean exceeded = allowedRequestCount >= apiKey.getDailyQuota();
        if (exceeded) {
            logger.info("API key id={} exceeded daily quota: {}/{}", apiKey.getId(), allowedRequestCount, apiKey.getDailyQuota());
        }
        return exceeded;
    }

    public void recordRequest(String apiKeyValue, String endpoint, String ipAddress, boolean wasAllowed) {
        Optional<APIKey> apiKeyOpt = apiKeyRepository.findByKeyValue(apiKeyValue);
        if (apiKeyOpt.isEmpty()) {
            logger.warn("Attempted to record request for non-existent API key '{}'", apiKeyValue);
            return;
        }

        APIKey apiKey = apiKeyOpt.get();

        RequestLog log = new RequestLog();
        log.setApiKeyId(apiKey.getId());
        log.setEndpoint(endpoint);
        log.setIpAddress(ipAddress);
        log.setTimestamp(LocalDateTime.now());
        log.setWasAllowed(wasAllowed);

        requestLogRepository.save(log);

        logger.info("Recorded request: apiKey='{}', endpoint='{}', ip='{}', allowed={}", apiKeyValue, endpoint, ipAddress, wasAllowed);
    }
}
