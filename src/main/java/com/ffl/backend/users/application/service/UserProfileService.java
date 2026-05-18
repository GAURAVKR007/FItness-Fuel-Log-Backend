package com.ffl.backend.users.application.service;

import com.ffl.backend.metrics.domain.entity.WeightLog;
import com.ffl.backend.metrics.domain.enums.WeightLogSource;
import com.ffl.backend.metrics.domain.repository.WeightLogRepository;
import com.ffl.backend.shared.exception.BadRequestException;
import com.ffl.backend.shared.exception.ResourceNotFoundException;
import com.ffl.backend.users.domain.entity.User;
import com.ffl.backend.nutrition.application.service.NutritionTargetService;
import com.ffl.backend.users.dto.response.UserProfileResponse;
import com.ffl.backend.users.dto.response.UserMeResponse;
import com.ffl.backend.users.domain.entity.UserProfile;
import com.ffl.backend.users.domain.enums.OnboardingStep;
import com.ffl.backend.users.domain.repository.UserProfileRepository;
import com.ffl.backend.users.domain.repository.UserRepository;
import com.ffl.backend.users.dto.request.SaveBasicInfoRequest;
import com.ffl.backend.users.dto.request.SaveBodyMetricsRequest;
import com.ffl.backend.users.dto.request.SaveGoalsRequest;
import com.ffl.backend.nutrition.application.service.NutritionCalculationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserRepository userRepository;

    private final UserProfileRepository
            userProfileRepository;

    private final WeightLogRepository
            weightLogRepository;

    private final NutritionTargetService
            nutritionTargetService;

    private final NutritionCalculationService
            nutritionCalculationService;

    @Transactional
    public void saveBasicInfo(
            UUID userId,
            SaveBasicInfoRequest request
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        UserProfile userProfile =
                userProfileRepository
                        .findByUserId(userId)
                        .orElse(
                                UserProfile.builder()
                                        .user(user)
                                        .onboardingCompleted(false)
                                        .build()
                        );

        if (userProfile.isOnboardingCompleted()) {

            throw new BadRequestException(
                    "Onboarding already completed"
            );
        }

        userProfile.setDisplayName(
                request.getDisplayName()
        );

        userProfile.setBirthDate(
                request.getBirthDate()
        );

        userProfile.setGender(
                request.getGender()
        );

        userProfile.setOnboardingStep(
                OnboardingStep.BODY_METRICS
        );

        userProfileRepository.save(
                userProfile
        );
    }

    @Transactional
    public void saveBodyMetrics(
            UUID userId,
            SaveBodyMetricsRequest request
    ) {

        UserProfile userProfile =
                userProfileRepository
                        .findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User profile not found"
                                )
                        );

        if (userProfile.isOnboardingCompleted()) {

            throw new BadRequestException(
                    "Onboarding already completed"
            );
        }

        if (userProfile.getOnboardingStep()
                != OnboardingStep.BODY_METRICS) {

            throw new BadRequestException(
                    "Basic info step must be completed first"
            );
        }

        userProfile.setHeightCm(
                request.getHeightCm()
        );

        userProfile.setCurrentWeightKg(
                request.getCurrentWeightKg()
        );

        userProfile.setOnboardingStep(
                OnboardingStep.GOALS
        );

        userProfileRepository.save(
                userProfile
        );

        WeightLog weightLog =
                WeightLog.builder()
                        .user(
                                userProfile.getUser()
                        )
                        .weightKg(
                                BigDecimal.valueOf(
                                        request.getCurrentWeightKg()
                                )
                        )
                        .loggedAt(
                                LocalDateTime.now()
                        )
                        .source(
                                WeightLogSource.ONBOARDING
                        )
                        .build();

        weightLogRepository.save(
                weightLog
        );
    }

    @Transactional
    public void saveGoals(
            UUID userId,
            SaveGoalsRequest request
    ) {

        UserProfile userProfile =
                userProfileRepository
                        .findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User profile not found"
                                )
                        );

        if (userProfile.isOnboardingCompleted()) {

            throw new BadRequestException(
                    "Onboarding already completed"
            );
        }

        if (userProfile.getOnboardingStep()
                != OnboardingStep.GOALS) {

            throw new BadRequestException(
                    "Body metrics step must be completed first"
            );
        }

        userProfile.setGoalType(
                request.getGoalType()
        );

        userProfile.setGoalWeightKg(
                request.getGoalWeightKg()
        );

        userProfile.setActivityLevel(
                request.getActivityLevel()
        );

        userProfile.setWeeklyGoalRate(
                request.getWeeklyGoalRate()
        );

        userProfile.setOnboardingCompleted(
                true
        );

        userProfile.setOnboardingCompletedAt(
                LocalDateTime.now()
        );

        userProfile.setOnboardingStep(
                OnboardingStep.COMPLETED
        );

        userProfileRepository.save(
                userProfile
        );

        nutritionTargetService
                .generateTargets(
                        userProfile
                );
    }



    public UserMeResponse getCurrentUser(
            UUID userId
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        UserProfile userProfile =
                userProfileRepository
                        .findByUserId(userId)
                        .orElse(null);

        if (userProfile == null) {

            return UserMeResponse.builder()
                    .email(
                            user.getEmail()
                    )
                    .displayName(null)
                    .onboardingCompleted(false)
                    .onboardingStep(null)
                    .nextStep(
                            OnboardingStep.BASIC_INFO
                    )
                    .build();
        }

        return UserMeResponse.builder()
                .email(
                        user.getEmail()
                )
                .displayName(
                        userProfile.getDisplayName()
                )
                .onboardingCompleted(
                        userProfile.isOnboardingCompleted()
                )
                .onboardingStep(
                        determineCompletedStep(
                                userProfile
                        )
                )
                .nextStep(
                        determineNextStep(
                                userProfile
                        )
                )
                .build();
    }

    private OnboardingStep determineCompletedStep(
            UserProfile userProfile
    ) {

        return switch (
                userProfile.getOnboardingStep()
                ) {

            case BASIC_INFO -> null;

            case BODY_METRICS ->
                    OnboardingStep.BASIC_INFO;

            case GOALS ->
                    OnboardingStep.BODY_METRICS;

            case COMPLETED ->
                    OnboardingStep.GOALS;
        };
    }

    private OnboardingStep determineNextStep(
            UserProfile userProfile
    ) {

        if (userProfile.isOnboardingCompleted()) {

            return null;
        }

        return userProfile.getOnboardingStep();
    }

    public UserProfileResponse getUserProfile(
            UUID userId
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        UserProfile userProfile =
                userProfileRepository
                        .findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User profile not found"
                                )
                        );

        BigDecimal bmi =
                nutritionCalculationService
                        .calculateBmi(
                                userProfile
                        );

        return UserProfileResponse.builder()
                .email(
                        user.getEmail()
                )
                .displayName(
                        userProfile.getDisplayName()
                )
                .birthDate(
                        userProfile.getBirthDate()
                )
                .gender(
                        userProfile.getGender()
                )
                .heightCm(
                        userProfile.getHeightCm()
                )
                .currentWeightKg(
                        userProfile.getCurrentWeightKg()
                )
                .goalWeightKg(
                        userProfile.getGoalWeightKg()
                )
                .goalType(
                        userProfile.getGoalType()
                )
                .activityLevel(
                        userProfile.getActivityLevel()
                )
                .weeklyGoalRate(
                        userProfile.getWeeklyGoalRate()
                )
                .bmi(
                        bmi
                )
                .bmiCategory(
                        nutritionCalculationService
                                .calculateBmiCategory(
                                        bmi
                                )
                )
                .build();
    }

    @Transactional
    public void updateBasicInfo(
            UUID userId,
            SaveBasicInfoRequest request
    ) {

        UserProfile userProfile =
                userProfileRepository
                        .findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User profile not found"
                                )
                        );

        userProfile.setDisplayName(
                request.getDisplayName()
        );

        userProfile.setBirthDate(
                request.getBirthDate()
        );

        userProfile.setGender(
                request.getGender()
        );

        userProfileRepository.save(
                userProfile
        );
    }

    @Transactional
    public void updateBodyMetrics(
            UUID userId,
            SaveBodyMetricsRequest request
    ) {

        UserProfile userProfile =
                userProfileRepository
                        .findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User profile not found"
                                )
                        );

        userProfile.setHeightCm(
                request.getHeightCm()
        );

        userProfile.setCurrentWeightKg(
                request.getCurrentWeightKg()
        );

        userProfileRepository.save(
                userProfile
        );

        nutritionTargetService
                .generateTargets(
                        userProfile
                );

        WeightLog weightLog =
                WeightLog.builder()
                        .user(
                                userProfile.getUser()
                        )
                        .weightKg(
                                BigDecimal.valueOf(
                                        request.getCurrentWeightKg()
                                )
                        )
                        .loggedAt(
                                LocalDateTime.now()
                        )
                        .source(
                                WeightLogSource.MANUAL
                        )
                        .build();

        weightLogRepository.save(
                weightLog
        );
    }

    @Transactional
    public void updateGoals(
            UUID userId,
            SaveGoalsRequest request
    ) {

        UserProfile userProfile =
                userProfileRepository
                        .findByUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User profile not found"
                                )
                        );

        userProfile.setGoalType(
                request.getGoalType()
        );

        userProfile.setGoalWeightKg(
                request.getGoalWeightKg()
        );

        userProfile.setActivityLevel(
                request.getActivityLevel()
        );

        userProfile.setWeeklyGoalRate(
                request.getWeeklyGoalRate()
        );

        userProfileRepository.save(
                userProfile
        );

        nutritionTargetService
                .generateTargets(
                        userProfile
                );
    }
}