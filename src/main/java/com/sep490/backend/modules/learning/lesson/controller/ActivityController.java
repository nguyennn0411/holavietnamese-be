package com.sep490.backend.modules.learning.lesson.controller;
import com.sep490.backend.modules.learning.authoring.service.ActivityService;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.lesson.service.ActivityProgressService;




import com.sep490.backend.common.security.LearnerPrincipal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * API học bài cho học viên: hoạt động, tiến độ bài/khóa, bắt đầu, hoàn thành.
 */
@RestController
@RequiredArgsConstructor
public class ActivityController {
  private final ActivityService activities;
  private final ActivityProgressService progress;

  /** Hoạt động của bài. */
  @GetMapping("/api/lessons/{id}/activities")
  public Object list(@PathVariable long id, @AuthenticationPrincipal LearnerPrincipal u) {
    return activities.activities(id, u.id(), false);
  }

  /** Tiến độ bài. */
  @GetMapping("/api/lessons/{id}/progress")
  public Object lessonProgress(@PathVariable long id, @AuthenticationPrincipal LearnerPrincipal u) {
    return progress.lessonProgress(u.id(), id);
  }

  /** Bắt đầu bài. */
  @PostMapping("/api/activities/{id}/start")
  public Object start(@PathVariable long id, @AuthenticationPrincipal LearnerPrincipal u) {
    return activities.interact(u.id(), id, null, false);
  }

  /** Hoàn thành hoạt động. */
  @PostMapping("/api/activities/{id}/complete")
  public Object complete(
      @PathVariable long id,
      @RequestBody(required = false) ContentRequests.Answer r,
      @AuthenticationPrincipal LearnerPrincipal u) {
    return activities.interact(u.id(), id, r == null ? null : r.answer(), true);
  }

  /** Tiến độ khóa. */
  @GetMapping("/api/courses/{id}/progress")
  public Object courseProgress(@PathVariable long id, @AuthenticationPrincipal LearnerPrincipal u) {
    return progress.courseProgress(u.id(), id);
  }

  /** Khóa học đã đăng ký. */
  @GetMapping("/api/users/me/courses")
  public Object enrolled(
      @RequestParam Map<String, String> p, @AuthenticationPrincipal LearnerPrincipal u) {
    return progress.myCourses(u.id(), p);
  }
}
