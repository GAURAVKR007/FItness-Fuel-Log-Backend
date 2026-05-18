package com.ffl.backend.metrics.domain.repository;

import com.ffl.backend.metrics.domain.entity.WeightLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WeightLogRepository
        extends JpaRepository<WeightLog, UUID> {

    List<WeightLog> findByUserIdOrderByLoggedAtDesc(
            UUID userId
    );
}