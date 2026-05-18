package com.ffl.backend.users.controller;

import com.ffl.backend.shared.annotation.CurrentUser;
import com.ffl.backend.shared.response.ApiResponse;
import com.ffl.backend.shared.security.UserPrincipal;
import com.ffl.backend.users.application.service.UserProfileService;
import com.ffl.backend.users.dto.request.SaveBasicInfoRequest;
import com.ffl.backend.users.dto.request.SaveBodyMetricsRequest;
import com.ffl.backend.users.dto.request.SaveGoalsRequest;
import com.ffl.backend.users.dto.response.UserMeResponse;
import com.ffl.backend.users.dto.response.UserProfileResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService
            userProfileService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserMeResponse>>
    getCurrentUser(
            @CurrentUser UserPrincipal userPrincipal
    ) {

        UserMeResponse userMeResponse =
                userProfileService.getCurrentUser(
                        userPrincipal.getUserId()
                );

        ApiResponse<UserMeResponse> response =
                ApiResponse.<UserMeResponse>builder()
                        .success(true)
                        .message(
                                "Current user fetched successfully"
                        )
                        .data(userMeResponse)
                        .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>>
    getUserProfile(
            @CurrentUser UserPrincipal userPrincipal
    ) {

        UserProfileResponse userProfileResponse =
                userProfileService.getUserProfile(
                        userPrincipal.getUserId()
                );

        ApiResponse<UserProfileResponse> response =
                ApiResponse.<UserProfileResponse>builder()
                        .success(true)
                        .message(
                                "User profile fetched successfully"
                        )
                        .data(userProfileResponse)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/onboarding/basic-info")
    public ResponseEntity<ApiResponse<Void>>
    saveBasicInfo(
            @CurrentUser UserPrincipal userPrincipal,

            @Valid
            @RequestBody
            SaveBasicInfoRequest request
    ) {

        userProfileService.saveBasicInfo(
                userPrincipal.getUserId(),
                request
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message(
                                "Basic info saved successfully"
                        )
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/onboarding/body-metrics")
    public ResponseEntity<ApiResponse<Void>>
    saveBodyMetrics(
            @CurrentUser UserPrincipal userPrincipal,

            @Valid
            @RequestBody
            SaveBodyMetricsRequest request
    ) {

        userProfileService.saveBodyMetrics(
                userPrincipal.getUserId(),
                request
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message(
                                "Body metrics saved successfully"
                        )
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/onboarding/goals")
    public ResponseEntity<ApiResponse<Void>>
    saveGoals(
            @CurrentUser UserPrincipal userPrincipal,

            @Valid
            @RequestBody
            SaveGoalsRequest request
    ) {

        userProfileService.saveGoals(
                userPrincipal.getUserId(),
                request
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message(
                                "Goals saved successfully"
                        )
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/profile/basic-info")
    public ResponseEntity<ApiResponse<Void>>
    updateBasicInfo(
            @CurrentUser UserPrincipal userPrincipal,

            @Valid
            @RequestBody
            SaveBasicInfoRequest request
    ) {

        userProfileService.updateBasicInfo(
                userPrincipal.getUserId(),
                request
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message(
                                "Basic info updated successfully"
                        )
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/profile/body-metrics")
    public ResponseEntity<ApiResponse<Void>>
    updateBodyMetrics(
            @CurrentUser UserPrincipal userPrincipal,

            @Valid
            @RequestBody
            SaveBodyMetricsRequest request
    ) {

        userProfileService.updateBodyMetrics(
                userPrincipal.getUserId(),
                request
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message(
                                "Body metrics updated successfully"
                        )
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/profile/goals")
    public ResponseEntity<ApiResponse<Void>>
    updateGoals(
            @CurrentUser UserPrincipal userPrincipal,

            @Valid
            @RequestBody
            SaveGoalsRequest request
    ) {

        userProfileService.updateGoals(
                userPrincipal.getUserId(),
                request
        );

        ApiResponse<Void> response =
                ApiResponse.<Void>builder()
                        .success(true)
                        .message(
                                "Goals updated successfully"
                        )
                        .data(null)
                        .build();

        return ResponseEntity.ok(response);
    }
}