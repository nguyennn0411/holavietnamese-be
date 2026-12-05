package com.sep490.backend.modules.learning.path.controller;
import com.sep490.backend.modules.learning.path.service.LearningPathService;
import com.sep490.backend.modules.learning.path.service.LearningPathAssessmentService;
import com.sep490.backend.modules.learning.path.dto.LearningPathRequests;



import com.sep490.backend.common.security.LearnerPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/learning-path")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('LEARNER', 'ADMIN', 'CONTENT_CREATOR')")
public class LearningPathController {
  private final LearningPathService paths;
  private final LearningPathAssessmentService assessments;

  @GetMapping("/me")
  public Object me(
      @RequestParam(required = false) Long courseId,
      @AuthenticationPrincipal LearnerPrincipal user) {
    return assessments.me(user.id(), courseId);
  }

  @GetMapping("/recommendation")
  public Object recommendation(@AuthenticationPrincipal LearnerPrincipal user) {
    return paths.recommendation(user.id());
  }

  @GetMapping("/next-recommendation")
  public Object nextRecommendation(@AuthenticationPrincipal LearnerPrincipal user) {
    return assessments.nextRecommendation(user.id());
  }

  @PostMapping("/apply")
  public Object apply(@Valid @RequestBody LearningPathRequests.Apply request,
      @AuthenticationPrincipal LearnerPrincipal user) {
    var courseIds = request.courseIds() == null || request.courseIds().isEmpty()
        ? request.courseId() == null ? java.util.List.<Long>of() : java.util.List.of(request.courseId())
        : request.courseIds();
    return assessments.withAssessment(user.id(), paths.apply(user.id(), courseIds));
  }

  @PatchMapping("/preferences")
  public Object preferences(@Valid @RequestBody LearningPathRequests.Preferences request,
      @AuthenticationPrincipal LearnerPrincipal user) {
    return assessments.withAssessment(user.id(), paths.updatePreferences(user.id(), request));
  }

  @PostMapping("/assessment/start")
  public Object startAssessment(@Valid @RequestBody LearningPathRequests.PathRevision request,
      @AuthenticationPrincipal LearnerPrincipal user) {
    return assessments.start(user.id(), request.revision());
  }

  @PostMapping("/assessment/submit")
  public Object submitAssessment(@Valid @RequestBody LearningPathRequests.AssessmentSubmission request,
      @AuthenticationPrincipal LearnerPrincipal user) {
    return assessments.submit(user.id(), request);
  }

  @PostMapping("/assessment/forfeit")
  public Object forfeitAssessment(@AuthenticationPrincipal LearnerPrincipal user) {
    return assessments.forfeit(user.id());
  }

  @PostMapping("/next")
  public Object next(@Valid @RequestBody LearningPathRequests.NextPath request,
      @AuthenticationPrincipal LearnerPrincipal user) {
    return assessments.advance(user.id(), request.revision(), request.courseIds());
  }
}
