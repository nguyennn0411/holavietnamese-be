package com.sep490.backend.modules.learning.path.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Các DTO request của lộ trình.
 */
public final class LearningPathRequests {
  private LearningPathRequests() {}

  /** Cập nhật mục tiêu/trình độ. */
  public record Preferences(
      @Pattern(regexp = "A1|A2|B1|B2|C1|C2") String level,
      @Pattern(regexp = "USER_CONFIRMED|PLACEMENT|PROFILE|ONBOARDING") String levelSource,
      List<@NotBlank @Size(max = 80) String> learningGoals,
      @Min(5) @Max(240) Integer dailyStudyMinutes,
      Instant placementTakenAt) {}

  /** Áp dụng khóa học. */
  public record Apply(Long courseId, List<@NotNull Long> courseIds) {}

  /** Phiên bản lộ trình. */
  public record PathRevision(@NotNull @PositiveOrZero Long revision) {}

  /** Lên cấp. */
  public record NextPath(
      @NotNull @PositiveOrZero Long revision,
      List<@NotNull Long> courseIds) {}

  /** Nộp bài kiểm tra. */
  public record AssessmentSubmission(
      @NotNull @PositiveOrZero Long revision,
      @NotNull @Positive Long attemptNumber,
      @NotNull @Size(max = 24) Map<@Positive Long, JsonNode> answers) {}
}
