package com.sep490.backend.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Kết quả khảo sát ban đầu (lý do, trình độ, mục tiêu…).
 */
@Getter
@Setter
public class OnboardingRequest extends RoleMutationProtectedRequest {
    @NotBlank(message = "Ngôn ngữ mẹ đẻ không được để trống")
    private String nativeLanguage;

    @NotBlank(message = "Mục tiêu học không được để trống")
    private String learningGoal;

    @NotBlank(message = "Trình độ mục tiêu không được để trống")
    private String targetLevel;

    private Integer dailyLearningGoalMinutes = 15;
    private String country;
}
