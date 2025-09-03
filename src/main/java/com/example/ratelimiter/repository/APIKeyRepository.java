package com.example.ratelimiter.repository;

import com.example.ratelimiter.entity.APIKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface APIKeyRepository extends JpaRepository<APIKey, Long> {
    Optional<APIKey> findByKeyValue(String keyValue);
}
