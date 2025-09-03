package com.example.ratelimiter.service;

import com.example.ratelimiter.repository.BlockedIpRepository;
import com.example.ratelimiter.repository.RequestLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CleanupService {

    private static final int REQUEST_LOG_RETENTION_DAYS = 30;  // keep last 30 days logs
    private static final int BLOCKED_IP_RETENTION_DAYS = 7;   // keep blocked IPs for 7 days max

    @Autowired
    private RequestLogRepository requestLogRepository;

    @Autowired
    private BlockedIpRepository blockedIpRepository;

    @Scheduled(cron = "0 0 2 * * ?")  // every day at 2 AM
    public void cleanupOldRequestLogs() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(REQUEST_LOG_RETENTION_DAYS);
        int deletedCount = requestLogRepository.deleteByTimestampBefore(cutoff);
        // Log cleanup info if desired
        System.out.println("Deleted " + deletedCount + " old request logs before " + cutoff);
    }

    @Scheduled(cron = "0 30 2 * * ?")  // every day at 2:30 AM
    public void cleanupExpiredBlockedIps() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(BLOCKED_IP_RETENTION_DAYS);
        int deletedCount = blockedIpRepository.deleteByCreatedAtBefore(cutoff);
        System.out.println("Deleted " + deletedCount + " old blocked IPs before " + cutoff);
    }
}
