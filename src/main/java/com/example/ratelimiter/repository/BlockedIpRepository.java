package com.example.ratelimiter.repository;

import com.example.ratelimiter.entity.BlockedIp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface BlockedIpRepository extends JpaRepository<BlockedIp, Long> {
    Optional<BlockedIp> findByIpAddress(String ipAddress);
    void deleteByIpAddress(String ipAddress);
    int deleteByCreatedAtBefore(LocalDateTime cutoff);
}
