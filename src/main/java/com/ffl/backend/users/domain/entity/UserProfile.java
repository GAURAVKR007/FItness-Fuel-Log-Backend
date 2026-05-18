package com.ffl.backend.users.domain.entity;

import com.ffl.backend.shared.base.AuditableEntity;
import com.ffl.backend.users.domain.enums.ActivityLevel;
import com.ffl.backend.users.domain.enums.Gender;
import com.ffl.backend.users.domain.enums.GoalType;
import com.ffl.backend.users.domain.enums.OnboardingStep;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile extends AuditableEntity {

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
    private String displayName;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    private Double heightCm;

    private Double currentWeightKg;

    private Double goalWeightKg;

    @Enumerated(EnumType.STRING)
    private ActivityLevel activityLevel;

    @Enumerated(EnumType.STRING)
    private GoalType goalType;

    private Double weeklyGoalRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OnboardingStep onboardingStep;

    @Column(nullable = false)
    private boolean onboardingCompleted;

    private LocalDateTime onboardingCompletedAt;
}