package com.ffl.backend.nutrition.domain.entity;

import com.ffl.backend.shared.base.AuditableEntity;
import com.ffl.backend.users.domain.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "nutrition_targets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NutritionTarget
        extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private User user;

    @Column(nullable = false)
    private Integer bmr;

    @Column(nullable = false)
    private Integer tdee;

    @Column(nullable = false)
    private Integer targetCalories;

    @Column(nullable = false)
    private Integer proteinGrams;

    @Column(nullable = false)
    private Integer carbsGrams;

    @Column(nullable = false)
    private Integer fatsGrams;

    @Column(
            nullable = false,
            precision = 4,
            scale = 2
    )
    private BigDecimal waterLiters;

    @Column(nullable = false)
    private LocalDateTime calculatedAt;
}