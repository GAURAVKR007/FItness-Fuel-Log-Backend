package com.ffl.backend.nutrition.domain.repository;

import com.ffl.backend.nutrition.domain.entity.NutritionTarget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface NutritionTargetRepository
        extends JpaRepository<NutritionTarget, UUID> {

    Optional<NutritionTarget>
    findByUserId(UUID userId);
}