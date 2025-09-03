package com.example.ratelimiter.controller;

import com.example.ratelimiter.entity.BlockedIp;
import com.example.ratelimiter.repository.BlockedIpRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/block-ip")
public class BlockedIpController {

    private static final Logger logger = LoggerFactory.getLogger(BlockedIpController.class);

    @Autowired
    private BlockedIpRepository blockedIpRepository;

    @PostMapping
    public ResponseEntity<BlockedIp> blockIp(@RequestBody BlockedIp blockedIp) {
        blockedIp.setCreatedAt(LocalDateTime.now());
        BlockedIp saved = blockedIpRepository.save(blockedIp);
        logger.info("Blocked IP address '{}' until '{}'", saved.getIpAddress(), saved.getBlockedUntil());
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<BlockedIp>> getBlockedIps() {
        List<BlockedIp> blockedIps = blockedIpRepository.findAll();
        logger.info("Retrieved {} blocked IP address(es)", blockedIps.size());
        return ResponseEntity.ok(blockedIps);
    }

    @DeleteMapping("/{ipAddress}")
    public ResponseEntity<Void> unblockIp(@PathVariable String ipAddress) {
        blockedIpRepository.findByIpAddress(ipAddress).ifPresent(blockedIp -> {
            blockedIpRepository.delete(blockedIp);
            logger.info("Unblocked IP address '{}'", ipAddress);
        });
        return ResponseEntity.noContent().build();
    }
}
