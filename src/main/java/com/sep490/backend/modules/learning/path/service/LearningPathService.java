package com.sep490.backend.modules.learning.path.service;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.learning.course.service.CourseService;
import com.sep490.backend.modules.learning.path.dto.LearningPathRequests;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import static com.sep490.backend.modules.learning.shared.repository.ContentStore.*;
import com.sep490.backend.common.exception.ContentException;
import java.text.Normalizer;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nghiệp vụ lộ trình học: xem, gợi ý, cập nhật mục tiêu, áp dụng khóa học.
 */
@Service
@RequiredArgsConstructor
public class LearningPathService {
  private static final List<String> LEVELS = List.of("A1", "A2", "B1", "B2", "C1", "C2");
  private static final Pattern RANGE = Pattern.compile("(?i)\\b(A1|A2|B1|B2|C1|C2)\\s*[-–/]\\s*(A1|A2|B1|B2|C1|C2)\\b");
  private static final Pattern UNIT_NUMBER = Pattern.compile("(?i)\\b(?:A1|A2|B1|B2|C1|C2)\\s*[._-]\\s*(\\d+)\\b");
  private static final Pattern FOUNDATION_HINT = Pattern.compile("(?iu)\\b(foundation|nền\\s*tảng|nen\\s*tang|nhập\\s*môn|nhap\\s*mon)\\b");
  private static final Map<String,List<String>> GOAL_KEYWORDS = Map.of(
      "travel", List.of("travel", "tourism", "transport", "traffic", "direction", "accommodation", "shopping", "food", "drink", "weather", "du lich", "giao thong", "phuong tien", "hoi duong", "cho o", "mua sam", "do an", "thuc uong", "thoi tiet"),
      "connection", List.of("family", "friend", "greeting", "introduction", "conversation", "daily life", "home", "gia dinh", "ban be", "chao hoi", "gioi thieu", "hoi thoai", "cuoc song", "nha o"),
      "work", List.of("work", "workplace", "business", "economy", "occupation", "office", "study", "school", "education", "professional", "cong viec", "noi lam viec", "kinh te", "nghe nghiep", "cong so", "hoc tap", "truong hoc", "giao duc"),
      "culture", List.of("culture", "heritage", "tradition", "festival", "history", "country", "society", "cuisine", "van hoa", "di san", "truyen thong", "le hoi", "lich su", "dat nuoc", "xa hoi", "am thuc"),
      "challenge", List.of("foundation", "comprehensive", "pronunciation", "tone", "grammar", "vocabulary", "skill", "advanced", "nen tang", "toan dien", "phat am", "thanh dieu", "ngu phap", "tu vung", "ky nang", "nang cao"),
      "other", List.of()
  );
  private static final Map<String,String> GOAL_ALIASES = Map.of(
      "daily_communication", "connection",
      "communication", "connection",
      "exam_vsl", "challenge",
      "study", "work"
  );
  private final ContentStore db;
  private final CourseService enrollments;
  private final NotificationPort notifications;

  /** Lộ trình của tôi. */
  @Transactional(readOnly = true)
  public Map<String,Object> me(long user) {
    return me(user, null);
  }

  @Transactional(readOnly = true)
  public Map<String,Object> me(long user, Long selectedCourseId) {
    var preferences = resolvedPreferences(user);
    var recommendation = recommendationFor(user, preferences);
    Long activeId = nullableId(preferences.get("activeCourseId"));
    var activePath = activePath(user);
    Map<String,Object> active = !activePath.isEmpty()
        ? activePath.stream()
            .filter(item -> !bool(item.get("courseCompleted")))
            .findFirst()
            .orElse(activePath.getLast())
        : (activeId == null ? null : course(activeId));
    if (activePath.isEmpty() && active != null) {
      var fallbackActive = new LinkedHashMap<>(active);
      enrichCourseProgress(user, fallbackActive);
      markPathLocks(List.of(fallbackActive));
      activePath = List.of(fallbackActive);
    }
    Map<String,Object> roadmapCourse = selectRoadmapCourse(activePath, active, recommendation, selectedCourseId);

    var result = new LinkedHashMap<String,Object>();
    result.put("preferences", preferences);
    result.put("requiresLevel", preferences.get("level") == null);
    result.put("recommendation", recommendation);
    result.put("activeCourse", active);
    result.put("activePath", activePath);
    result.put("roadmapCourse", roadmapCourse);
    result.put("roadmapPreview", active == null && roadmapCourse != null);
    result.put("continueLearning", continueLearning(user));
    if (roadmapCourse != null) {
      long selectedId = id(roadmapCourse, "id");
      roadmapCourse.put("isEnrolled", db.count("SELECT COUNT(*) FROM enrollments WHERE user_id=? AND course_id=?"
          + " AND status NOT IN ('CANCELLED','DROPPED')", user, selectedId) > 0);
      roadmapCourse.put("inActivePath", db.count("SELECT COUNT(*) FROM learning_path_courses WHERE user_id=? AND course_id=?",
          user, selectedId) > 0);
    }
    var roadmap = roadmapCourse == null ? List.<Map<String,Object>>of()
        : roadmap(user, id(roadmapCourse,"id"), bool(roadmapCourse.get("pathLocked")));
    // A path course that is not open yet can be previewed, but all its lessons and assessments stay locked.
    if (roadmapCourse != null && bool(roadmapCourse.get("pathLocked"))) {
      roadmap.forEach(module -> {
        if (module.get("lessons") instanceof List<?> lessons) lessons.forEach(lesson -> {
          if (lesson instanceof Map<?,?> item && !"COMPLETED".equals(item.get("state"))) cast(item).put("state", "LOCKED");
        });
        if (module.get("milestone") instanceof Map<?,?> milestone && !"COMPLETED".equals(milestone.get("state"))) {
          module.put("milestone", Map.of("type", Objects.toString(milestone.get("type"), "MODULE_CHECKPOINT"), "state", "LOCKED"));
        }
        if (module.get("assessment") instanceof Map<?,?> assessment && !"COMPLETED".equals(assessment.get("state"))) {
          cast(assessment).put("state", "LOCKED");
        }
      });
    }
    result.put("roadmap", roadmap);
    result.put("progress", activePath.isEmpty() ? emptyProgress() : pathProgress(user, activePath));
    return result;
  }

  /** Gợi ý khóa học. */
  @Transactional(readOnly = true)
  public Map<String,Object> recommendation(long user) {
    return recommendationFor(user, resolvedPreferences(user));
  }

  /** Cập nhật mục tiêu/trình độ. */
  @Transactional
  public Map<String,Object> updatePreferences(long user, LearningPathRequests.Preferences request) {
    if ((request.level() == null) != (request.levelSource() == null))
      throw new LearningException(LearningException.Kind.INVALID, "Trình độ và nguồn xác định trình độ phải được cập nhật cùng nhau");
    db.one("SELECT id FROM users WHERE id=? FOR UPDATE", user);
    ensureRow(user);
    String goals = request.learningGoals() == null ? null : db.encode(request.learningGoals().stream()
        .map(String::trim).filter(s -> !s.isBlank()).distinct().toList());
    String source = request.levelSource();
    String requestedLevel = level(request.level());
    Instant placementAt = "PLACEMENT".equals(source)
        ? Objects.requireNonNullElseGet(request.placementTakenAt(), Instant::now)
        : request.placementTakenAt();
    if ("PLACEMENT".equals(source)) {
      var current = db.one("SELECT placement_taken_at FROM learning_path_preferences WHERE user_id=?", user);
      Object storedAt = current.get("placementTakenAt");
      if (storedAt instanceof Timestamp storedTimestamp && placementAt != null
          && storedTimestamp.toInstant().isAfter(placementAt)) {
        source = null;
        requestedLevel = null;
        placementAt = null;
      }
    }
    String confirmed = "USER_CONFIRMED".equals(source) ? requestedLevel : null;
    String placement = "PLACEMENT".equals(source) ? requestedLevel : null;
    String onboarding = "ONBOARDING".equals(source) ? requestedLevel : null;
    db.update("UPDATE learning_path_preferences SET confirmed_level=COALESCE(?,confirmed_level),"
        + " placement_level=COALESCE(?,placement_level),placement_taken_at=COALESCE(?,placement_taken_at),"
        + " onboarding_level=COALESCE(?,onboarding_level),level_source=COALESCE(?,level_source),"
        + " learning_goals=COALESCE(?,learning_goals),daily_study_minutes=COALESCE(?,daily_study_minutes),"
        + " preference_version=preference_version+1,updated_at=CURRENT_TIMESTAMP WHERE user_id=?",
        confirmed, placement, placementAt == null ? null : Timestamp.from(placementAt),
        onboarding, source, goals, request.dailyStudyMinutes(), user);
    if (requestedLevel != null && Set.of("USER_CONFIRMED","PROFILE").contains(source))
      db.update("UPDATE users SET target_level=?,updated_at=CURRENT_TIMESTAMP WHERE id=?", requestedLevel, user);

    if (source != null && !Set.of("ONBOARDING", "PLACEMENT").contains(source)) {
      notifications.sendOnce(user, NotificationMessage.standard(
          "Tùy chỉnh lộ trình học đã lưu",
          "Mục tiêu và trình độ học tập của bạn đã được cập nhật thành công.",
          NotificationType.COURSE,
          "/learning-path").withEnglish(
          "Learning path preferences saved",
          "Your learning goals and level were updated successfully.")
          .withEvent(NotificationEventCode.LEARNING_PATH_PREFERENCES_SAVED),
          "LP_PREF_UPDATED:" + user + ":" + (System.currentTimeMillis() / 120_000));
    }

    return me(user);
  }

  /** Áp dụng khóa học. */
  @Transactional
  public Map<String,Object> apply(long user, long courseId) {
    return apply(user, List.of(courseId));
  }

  @Transactional
  public Map<String,Object> apply(long user, List<Long> requestedCourseIds) {
    var distinctRequestedIds = requestedCourseIds == null ? List.<Long>of() : requestedCourseIds.stream()
        .filter(Objects::nonNull).distinct().limit(12).toList();
    if (distinctRequestedIds.isEmpty()) throw new LearningException(LearningException.Kind.INVALID, "Lộ trình phải có ít nhất một khóa học");
    List<Map<String,Object>> selectedCourses = sortCoursesInCurriculumOrder(distinctRequestedIds.stream().map(courseId -> {
      Map<String,Object> selected = course(courseId);
      if (selected == null) throw ContentException.missing("COURSE_NOT_PUBLISHED");
      return selected;
    }).toList());
    List<Long> courseIds = selectedCourses.stream().map(selected -> id(selected, "id")).toList();
    requireLevelCourses(user, courseIds);
    ensureRow(user);
    var current = db.one("SELECT active_course_id,preference_version FROM learning_path_preferences WHERE user_id=? FOR UPDATE", user);
    Long active = nullableId(current.get("activeCourseId"));
    long currentVersion = current.get("preferenceVersion") instanceof Number number
        ? number.longValue() : 0;
    var storedPath = db.rows("SELECT course_id FROM learning_path_courses WHERE user_id=? ORDER BY position", user)
        .stream().map(row -> ((Number) row.get("courseId")).longValue()).toList();
    validatePathCourseRetention(user, storedPath, selectedCourses, courseIds);
    courseIds.forEach(courseId -> enrollments.enroll(user, courseId));
    boolean pathChanged = !storedPath.equals(courseIds);
    if (pathChanged) {
      db.update("DELETE FROM learning_path_courses WHERE user_id=?", user);
      for (int index=0; index<courseIds.size(); index++)
        db.update("INSERT INTO learning_path_courses(user_id,course_id,position) VALUES(?,?,?)",
            user, courseIds.get(index), index + 1);
    }
    long firstCourseId = courseIds.getFirst();
    boolean pathStateChanged = !Objects.equals(active, firstCourseId) || pathChanged;
    if (pathStateChanged) {
      db.update("UPDATE learning_path_preferences SET active_course_id=?,path_revision=path_revision+1,"
          + " preference_version=preference_version+1,updated_at=CURRENT_TIMESTAMP WHERE user_id=?",
          firstCourseId, user);
      db.update("""
          UPDATE learning_path_assessments SET status='CANCELLED',score_percent=NULL,review_json=NULL,completed_at=NULL
          WHERE user_id=? AND status='IN_PROGRESS'
          """, user);
    }

    String courseTitles = selectedCourses.stream()
        .map(item -> Objects.toString(item.get("title"), ""))
        .filter(title -> !title.isBlank())
        .collect(java.util.stream.Collectors.joining(", "));
    long appliedVersion = currentVersion + (pathStateChanged ? 1 : 0);
    notifications.sendOnce(user, NotificationMessage.standard(
        "Đã áp dụng lộ trình học tập",
        "Lộ trình gồm " + courseIds.size() + " khóa học đã được thiết lập"
            + (courseTitles.isBlank() ? "." : ": " + courseTitles + ".")
            + " Hãy bắt đầu khóa học đầu tiên ngay!",
        NotificationType.COURSE,
        "/learning-path").withEnglish(
        "Learning path applied",
        "Your path with " + courseIds.size() + (courseIds.size() == 1 ? " course" : " courses") + " is set up"
            + (courseTitles.isBlank() ? "." : ": " + courseTitles + ".")
            + " Start your first course now!")
        .withEvent(NotificationEventCode.LEARNING_PATH_APPLIED),
        "LEARNING_PATH_APPLIED:" + user + ":" + appliedVersion);

    return me(user);
  }

  private Map<String,Object> resolvedPreferences(long user) {
    var userRow = db.one("SELECT target_level,learning_goal,daily_learning_goal_minutes FROM users WHERE id=?", user);
    var rows = db.rows("SELECT * FROM learning_path_preferences WHERE user_id=?", user);
    var stored = rows.isEmpty() ? new LinkedHashMap<String,Object>() : new LinkedHashMap<>(rows.getFirst());
    String confirmed = level(stored.get("confirmedLevel"));
    String placement = level(stored.get("placementLevel"));
    String profile = level(userRow.get("targetLevel"));
    String onboarding = level(stored.get("onboardingLevel"));
    String resolved = first(confirmed, placement, profile, onboarding);
    String source = confirmed != null ? "USER_CONFIRMED" : placement != null ? "PLACEMENT"
        : profile != null ? "PROFILE" : onboarding != null ? "ONBOARDING" : null;
    stored.put("level", resolved);
    stored.put("levelSource", source);
    stored.put("learningGoals", goals(stored.get("learningGoals"), userRow.get("learningGoal")));
    Object storedMinutes = stored.get("dailyStudyMinutes");
    stored.put("dailyStudyMinutes", storedMinutes != null ? storedMinutes : userRow.get("dailyLearningGoalMinutes"));
    return stored;
  }

  private Map<String,Object> recommendationFor(long user, Map<String,Object> preferences) {
    String target = (String) preferences.get("level");
    var result = new LinkedHashMap<String,Object>();
    result.put("level", target);
    result.put("levelSource", preferences.get("levelSource"));
    if (target == null) {
      result.put("requiresLevel", true);
      result.put("recommendedCourse", null);
      result.put("recommendedPath", List.of());
      result.put("courses", List.of());
      result.put("nearestCourses", List.of());
      return result;
    }
    var goals = list(preferences.get("learningGoals"));
    var courses = db.rows("SELECT id,code,slug,title,title_vi,description,description_vi,level,thumbnail_url,"
        + "estimated_duration,learning_outcomes,is_free,is_required FROM courses WHERE status='PUBLISHED' ORDER BY updated_at DESC,id");
    courses.removeIf(c -> !supportedLevel(c));
    courses.forEach(c -> score(c,target,goals));
    courses.sort(Comparator.<Map<String,Object>>comparingInt(c -> ((Number)c.get("recommendationScore")).intValue()).reversed()
        .thenComparing(c -> id(c,"id")));
    var exact = courses.stream().filter(c -> bool(c.get("levelMatch"))).toList();
    // Keep highest goal-match as recommendedCourse, while presenting the path & course list in strict curriculum order (A2.1, A2.2, …).
    var orderedExact = inCourseOrder(exact);
    var recommendedPath = withAllRequired(orderedExact, orderedExact.stream().limit(8).toList());
    result.put("requiresLevel", false);
    result.put("recommendedCourse", exact.isEmpty() ? null : exact.getFirst());
    result.put("recommendedPath", recommendedPath);
    result.put("courses", orderedExact);
    result.put("nearestCourses", exact.isEmpty() ? courses.stream().limit(3).toList() : List.of());
    return result;
  }

  List<String> allLevels() {
    return LEVELS;
  }

  String nextLevelAfter(String currentLevel) {
    if (currentLevel == null) return null;
    int currentIndex = LEVELS.indexOf(currentLevel.trim().toUpperCase(Locale.ROOT));
    if (currentIndex < 0 || currentIndex + 1 >= LEVELS.size()) return null;
    return LEVELS.get(currentIndex + 1);
  }

  String assessedLevel(List<Map<String,Object>> courses) {
    int highest = courses.stream().mapToInt(course -> range(course)[1]).max().orElseThrow();
    return LEVELS.get(highest);
  }

  Map<String,Object> nextLevelRecommendation(long user, String assessedLevel, List<Long> completedCourses) {
    String nextLevel = nextLevelAfter(assessedLevel);
    if (nextLevel == null) {
      return Map.of("recommendedPath", List.of(), "nearestCourses", List.of());
    }
    var excludedIds = new HashSet<Long>(completedCourses == null ? List.of() : completedCourses);
    db.rows("SELECT DISTINCT course_id FROM enrollments WHERE user_id=? AND status='COMPLETED'", user)
        .forEach(row -> excludedIds.add(id(row, "courseId")));
    var preferences = resolvedPreferences(user);
    preferences.put("level", nextLevel);
    var recommendation = recommendationFor(user, preferences);
    // A required course of the next level is always offered: the next path cannot be applied without it.
    var eligible = ((List<?>) recommendation.get("courses")).stream()
        .map(course -> cast((Map<?, ?>) course))
        .filter(course -> !excludedIds.contains(id(course, "id"))
            && (bool(course.get("prerequisitesSatisfied")) || bool(course.get("isRequired"))))
        .toList();
    var courses = withAllRequired(eligible, eligible.stream().limit(8).toList());
    int currentIndex = LEVELS.indexOf(assessedLevel.trim().toUpperCase(Locale.ROOT));
    var nearest = courses.isEmpty()
        ? ((List<?>) recommendation.get("nearestCourses")).stream()
            .map(course -> cast((Map<?, ?>) course))
            .filter(course -> !excludedIds.contains(id(course, "id")) && range(course)[0] > currentIndex)
            .limit(3).toList()
        : List.<Map<String,Object>>of();
    var out = new LinkedHashMap<String,Object>();
    out.put("level", nextLevel);
    out.put("recommendedPath", courses);
    out.put("nearestCourses", nearest);
    return out;
  }

  List<Map<String,Object>> remainingRequirements(List<Map<String,Object>> activePath) {
    var remaining = new ArrayList<Map<String,Object>>();
    for (var course : activePath) {
      if (bool(course.get("courseCompleted"))) continue;
      long totalLessons = ((Number) course.getOrDefault("totalLessons", 0L)).longValue();
      long completedLessons = ((Number) course.getOrDefault("completedLessons", 0L)).longValue();
      long remainingLessons = Math.max(0L, totalLessons - completedLessons);
      Long finalQuizId = nullableId(course.get("finalQuizId"));
      boolean finalQuizPassed = bool(course.get("finalQuizPassed"));
      var item = new LinkedHashMap<String,Object>();
      item.put("id", id(course, "id"));
      item.put("title", course.get("title"));
      item.put("titleVi", course.get("titleVi"));
      item.put("level", course.get("level"));
      item.put("totalLessons", totalLessons);
      item.put("completedLessons", completedLessons);
      item.put("remainingLessons", remainingLessons);
      item.put("finalQuizId", finalQuizId);
      item.put("finalQuizTitle", course.get("finalQuizTitle"));
      item.put("finalQuizTitleVi", course.get("finalQuizTitleVi"));
      item.put("quizPending", finalQuizId != null && !finalQuizPassed);
      item.put("nextLesson", course.get("nextLesson"));
      remaining.add(item);
    }
    return remaining;
  }

  private Map<String,Object> selectRoadmapCourse(
      List<Map<String,Object>> activePath,
      Map<String,Object> active,
      Map<String,Object> recommendation,
      Long selectedCourseId) {
    if (selectedCourseId != null) {
      var chosen = activePath.stream()
          .filter(item -> id(item, "id") == selectedCourseId)
          .findFirst().orElse(null);
      if (chosen != null) return chosen;
    }
    if (!activePath.isEmpty()) {
      return activePath.stream()
          .filter(item -> !bool(item.get("courseCompleted")))
          .findFirst()
          .orElse(activePath.getLast());
    }
    if (active != null) return active;
    if (recommendation.get("recommendedCourse") instanceof Map<?,?> candidate) return cast(candidate);
    return null;
  }

  private List<Map<String,Object>> activePath(long user) {
    var courses = db.rows("SELECT c.id,c.code,c.slug,c.title,c.title_vi,c.description,c.description_vi,c.level,"
        + "c.thumbnail_url,c.estimated_duration,c.learning_outcomes,c.is_free,c.is_required,c.final_assessment_quiz_id,p.position "
        + "FROM learning_path_courses p JOIN courses c ON c.id=p.course_id "
        + "WHERE p.user_id=? AND c.status='PUBLISHED' ORDER BY p.position", user);
    var orderedCourses = sortCoursesInCurriculumOrder(courses);
    orderedCourses.forEach(course -> enrichCourseProgress(user, course));
    markPathLocks(orderedCourses);
    return orderedCourses;
  }

  /**
   * Path courses are learned one by one: a course opens once the courses before it are completed.
   * Each later course gets pathLocked=true and unlockAfter* = the course right before it.
   * A course without published lessons never blocks (same rule as lesson access).
   */
  static void markPathLocks(List<Map<String,Object>> path) {
    boolean blocked = false;
    Map<String,Object> previous = null;
    for (var course : path) {
      boolean completed = bool(course.get("courseCompleted"));
      boolean locked = blocked && !completed;
      course.put("pathLocked", locked);
      if (locked && previous != null) {
        course.put("unlockAfterCourseId", previous.get("id"));
        course.put("unlockAfterTitle", previous.get("title"));
        course.put("unlockAfterTitleVi", previous.get("titleVi"));
      }
      long lessons = course.get("totalLessons") instanceof Number n ? n.longValue() : 0L;
      if (!completed && lessons > 0) blocked = true;
      previous = course;
    }
  }

  /** The shown courses plus every required course of the list, in curriculum order. */
  private List<Map<String,Object>> withAllRequired(List<Map<String,Object>> all, List<Map<String,Object>> shown) {
    var result = new ArrayList<>(shown);
    var shownIds = new HashSet<Long>();
    shown.forEach(course -> shownIds.add(id(course, "id")));
    for (var course : all) {
      if (bool(course.get("isRequired")) && shownIds.add(id(course, "id"))) result.add(course);
    }
    return inCourseOrder(result);
  }

  /**
   * Khóa bắt buộc (đã xuất bản) của cấp độ mà học viên chưa chọn và chưa học xong.
   * Danh sách được xét lúc áp dụng lộ trình, nên khóa bắt buộc thêm sau không ảnh hưởng lộ trình đang học.
   */
  List<Map<String,Object>> missingRequiredCourses(long user, String level, Collection<Long> chosenIds) {
    if (level == null || level.isBlank()) return List.of();
    int target = LEVELS.indexOf(level.trim().toUpperCase(Locale.ROOT));
    if (target < 0) return List.of();
    var chosen = new HashSet<>(chosenIds);
    var missing = new ArrayList<Map<String,Object>>();
    for (var course : db.rows("SELECT id,code,slug,title,title_vi,level FROM courses"
        + " WHERE status='PUBLISHED' AND is_required=true ORDER BY id")) {
      if (!supportedLevel(course)) continue;
      int[] courseRange = range(course);
      if (target < courseRange[0] || target > courseRange[1]) continue;
      long courseId = id(course, "id");
      if (chosen.contains(courseId)) continue;
      if (db.count("SELECT COUNT(*) FROM enrollments WHERE user_id=? AND course_id=? AND status='COMPLETED'",
          user, courseId) > 0) continue;
      missing.add(course);
    }
    return inCourseOrder(missing);
  }

  private void requireLevelCourses(long user, List<Long> courseIds) {
    String level = (String) resolvedPreferences(user).get("level");
    var missing = missingRequiredCourses(user, level, courseIds);
    if (missing.isEmpty()) return;
    String titles = missing.stream()
        .map(course -> Objects.toString(course.get("titleVi"), Objects.toString(course.get("title"), "")))
        .collect(java.util.stream.Collectors.joining(", "));
    throw new LearningException(LearningException.Kind.INVALID,
        "Lộ trình cấp " + level + " phải có các khóa học bắt buộc: " + titles + ".");
  }

  private void validatePathCourseRetention(
      long user,
      List<Long> storedPath,
      List<Map<String,Object>> selectedCourses,
      List<Long> requestedCourseIds
  ) {
    if (storedPath.isEmpty() || storedPath.equals(requestedCourseIds)) return;
    Set<Long> requestedSet = new HashSet<>(requestedCourseIds);
    Set<String> requestedLevels = selectedCourses.stream()
        .map(c -> Objects.toString(c.get("level"), "").trim().toUpperCase(Locale.ROOT))
        .filter(level -> !level.isBlank())
        .collect(java.util.stream.Collectors.toSet());
    for (Long existingId : storedPath) {
      Map<String,Object> existing = course(existingId);
      if (existing == null) continue;
      enrichCourseProgress(user, existing);
      String existingTitle = Objects.toString(existing.get("titleVi"), Objects.toString(existing.get("title"), ""));
      if (bool(existing.get("courseInProgress"))) {
        throw new LearningException(LearningException.Kind.CONFLICT,
            "Hãy hoàn thành khóa học đang học dở (" + existingTitle + ") trước khi thay đổi lộ trình.");
      }
      if (requestedSet.contains(existingId)) continue;
      String existingLevel = Objects.toString(existing.get("level"), "").trim().toUpperCase(Locale.ROOT);
      if (bool(existing.get("courseCompleted")) && !existingLevel.isBlank() && requestedLevels.contains(existingLevel)) {
        throw new LearningException(LearningException.Kind.CONFLICT,
            "Không thể bỏ khóa học đã hoàn thành (" + existingTitle + ") khỏi lộ trình cùng trình độ.");
      }
    }
  }

  private void enrichCourseProgress(long user, Map<String,Object> course) {
    long courseId = id(course, "id");
    var enrollmentRows = db.rows(
        "SELECT id,status FROM enrollments WHERE user_id=? AND course_id=? AND status NOT IN ('CANCELLED','DROPPED') ORDER BY id DESC LIMIT 1",
        user, courseId);
    Long enrollmentId = enrollmentRows.isEmpty() ? null : id(enrollmentRows.getFirst(), "id");
    long totalLessons = db.count("SELECT count(*) FROM lessons WHERE course_id=? AND published=true", courseId);
    long completedLessons = enrollmentId == null ? 0L : db.count(
        "SELECT count(*) FROM lesson_progress p JOIN lessons l ON l.id=p.lesson_id"
            + " WHERE p.enrollment_id=? AND p.status='COMPLETED' AND l.published=true",
        enrollmentId);
    long inProgressLessons = enrollmentId == null ? 0L : db.count(
        "SELECT count(*) FROM lesson_progress p JOIN lessons l ON l.id=p.lesson_id"
            + " WHERE p.enrollment_id=? AND p.status<>'COMPLETED' AND l.published=true",
        enrollmentId);
    var quizRows = db.rows("""
        SELECT q.id, q.title, q.title_vi, q.passing_score
        FROM courses c
        JOIN quizzes q ON (q.id = c.final_assessment_quiz_id OR (q.course_id = c.id AND q.quiz_type = 'COURSE'))
        WHERE c.id = ? AND q.status = 'PUBLISHED'
        ORDER BY CASE WHEN q.id = c.final_assessment_quiz_id THEN 0 ELSE 1 END, q.id
        LIMIT 1
        """, courseId);
    Long finalQuizId = null;
    boolean finalQuizPassed = false;
    if (!quizRows.isEmpty()) {
      var quiz = quizRows.getFirst();
      finalQuizId = id(quiz, "id");
      finalQuizPassed = db.count(
          "SELECT count(*) FROM quiz_attempts WHERE user_id=? AND quiz_id=? AND status='SUBMITTED' AND passed=true",
          user, finalQuizId) > 0;
      course.put("finalQuizTitle", quiz.get("title"));
      course.put("finalQuizTitleVi", quiz.get("titleVi"));
      course.put("finalQuizPassingScore", quiz.get("passingScore"));
    }
    course.put("finalQuizId", finalQuizId);
    course.put("finalQuizPassed", finalQuizPassed);
    long completedActivities = db.count(
        "SELECT count(*) FROM activity_progress p JOIN lesson_activities a ON a.id=p.activity_id"
            + " JOIN lessons l ON l.id=a.lesson_id"
            + " WHERE p.user_id=? AND p.status='COMPLETED' AND l.course_id=? AND l.published=true",
        user, courseId);
    long submittedCourseQuizzes = db.count(
        "SELECT count(*) FROM quiz_attempts qa JOIN quizzes q ON q.id=qa.quiz_id"
            + " WHERE qa.user_id=? AND qa.status='SUBMITTED' AND q.course_id=?",
        user, courseId);
    boolean allLessonsCompleted = totalLessons > 0 && completedLessons == totalLessons;
    boolean courseCompleted = allLessonsCompleted && (finalQuizId == null || finalQuizPassed);
    boolean courseStarted = courseCompleted || completedLessons > 0 || completedActivities > 0 || submittedCourseQuizzes > 0;
    course.put("totalLessons", totalLessons);
    course.put("completedLessons", completedLessons);
    course.put("completedActivities", completedActivities);
    course.put("inProgressLessons", inProgressLessons);
    course.put("progressPercentage", totalLessons == 0 ? 0L : completedLessons * 100 / totalLessons);
    course.put("allLessonsCompleted", allLessonsCompleted);
    course.put("courseCompleted", courseCompleted);
    course.put("courseStarted", courseStarted);
    course.put("courseInProgress", courseStarted && !courseCompleted);
    List<Map<String,Object>> nextLessons = enrollmentId == null
        ? db.rows("SELECT id,title,title_vi FROM lessons WHERE course_id=? AND published=true ORDER BY lesson_order,id LIMIT 1", courseId)
        : db.rows("SELECT l.id,l.title,l.title_vi FROM lessons l LEFT JOIN lesson_progress p"
            + " ON p.lesson_id=l.id AND p.enrollment_id=? WHERE l.course_id=? AND l.published=true"
            + " AND (p.status IS NULL OR p.status<>'COMPLETED') ORDER BY l.lesson_order,l.id LIMIT 1",
            enrollmentId, courseId);
    course.put("nextLesson", nextLessons.isEmpty() ? null : nextLessons.getFirst());
  }

  private List<Map<String,Object>> continueLearning(long user) {
    var rows = db.rows("SELECT c.id,c.title,c.title_vi,c.description,c.description_vi,c.level,c.thumbnail_url,"
        + "e.id AS enrollment_id,e.status,e.last_accessed_lesson_id,"
        + "(SELECT count(*) FROM lessons l WHERE l.course_id=c.id AND l.published=true) AS total_lessons,"
        + "(SELECT count(*) FROM lesson_progress p JOIN lessons l ON l.id=p.lesson_id WHERE p.enrollment_id=e.id"
        + " AND p.status='COMPLETED' AND l.published=true) AS completed_lessons "
        + "FROM enrollments e JOIN courses c ON c.id=e.course_id WHERE e.user_id=?"
        + " AND e.status IN ('ACTIVE','IN_PROGRESS','NOT_STARTED') ORDER BY e.last_accessed_at DESC,e.enrolled_at DESC", user);
    rows.forEach(r -> {
      long total=((Number)r.get("totalLessons")).longValue(), done=((Number)r.get("completedLessons")).longValue();
      r.put("progressPercentage", total == 0 ? 0 : done * 100 / total);
      var next = db.rows("SELECT l.id,l.title,l.title_vi FROM lessons l LEFT JOIN lesson_progress p"
          + " ON p.lesson_id=l.id AND p.enrollment_id=? WHERE l.course_id=? AND l.published=true"
          + " AND (p.status IS NULL OR p.status<>'COMPLETED') ORDER BY l.lesson_order,l.id", r.get("enrollmentId"), r.get("id"));
      r.put("nextLesson", next.isEmpty() ? null : next.getFirst());
    });
    return rows;
  }

  private List<Map<String,Object>> roadmap(long user,long courseId,boolean pathLocked) {
    var enrollment = db.rows("SELECT id FROM enrollments WHERE user_id=? AND course_id=?"
        + " AND status NOT IN ('CANCELLED','DROPPED')", user, courseId);
    Long enrollmentId = enrollment.isEmpty() ? null : id(enrollment.getFirst(),"id");
    var modules = db.rows("SELECT id,title_en AS title,title_vi,description_en AS description,description_vi,sort_order"
        + " FROM course_units WHERE course_id=? AND status='PUBLISHED' ORDER BY sort_order,id", courseId);
    for (var module : modules) {
      var lessons = db.rows("SELECT id,title,title_vi,description,description_vi,estimated_duration,lesson_order"
          + " FROM lessons WHERE course_id=? AND unit_id=? AND published=true ORDER BY unit_sort_order,lesson_order,id",
          courseId, module.get("id"));
      for (var lesson : lessons) {
        String progress = enrollmentId == null ? null : db.rows("SELECT status FROM lesson_progress WHERE enrollment_id=? AND lesson_id=?",
            enrollmentId, lesson.get("id")).stream().findFirst().map(r -> Objects.toString(r.get("status"),null)).orElse(null);
        long unmetPrerequisites = db.count("SELECT count(*) FROM lesson_prerequisites r WHERE r.lesson_id=?"
            + " AND NOT EXISTS (SELECT 1 FROM lesson_progress p JOIN enrollments e ON e.id=p.enrollment_id"
            + " WHERE p.lesson_id=r.prerequisite_lesson_id AND e.user_id=? AND e.course_id=? AND p.status='COMPLETED')",
            lesson.get("id"), user, courseId);
        String state;
        if ("COMPLETED".equals(progress)) state="COMPLETED";
        else if (progress != null) state="IN_PROGRESS";
        else if (unmetPrerequisites == 0) state="AVAILABLE";
        else state="LOCKED";
        String lockReason = enrollmentId == null ? "ENROLLMENT_REQUIRED"
            : pathLocked ? "PATH_COURSE_LOCKED"
            : unmetPrerequisites > 0 ? "LESSON_LOCKED" : null;
        if (lockReason != null && !"COMPLETED".equals(state)) state="LOCKED";
        lesson.put("state",state);
        lesson.put("unmetPrerequisites", unmetPrerequisites);
        lesson.put("isEnrolled", enrollmentId != null);
        lesson.put("canAccess", lockReason == null);
        lesson.put("lockReason", lockReason);
      }
      module.put("lessons",lessons);
      boolean completed = !lessons.isEmpty() && lessons.stream().allMatch(l -> "COMPLETED".equals(l.get("state")));
      module.put("milestone", Map.of("type","MODULE_CHECKPOINT","state",completed ? "COMPLETED" : "LOCKED"));
    }
    var courseQuiz = db.rows("SELECT id,title,title_vi,passing_score FROM quizzes WHERE course_id=?"
        + " AND quiz_type='COURSE' AND status='PUBLISHED' ORDER BY id", courseId);
    if (!modules.isEmpty() && !courseQuiz.isEmpty()) {
      var assessment = courseQuiz.getFirst();
      boolean passed = db.count("SELECT count(*) FROM quiz_attempts WHERE user_id=? AND quiz_id=? AND status='SUBMITTED' AND passed=true",
          user, assessment.get("id")) > 0;
      // A course final may itself be the last required activity of the last lesson.
      // Requiring that lesson to be COMPLETED would keep this card locked forever.
      boolean precedingLessonsDone = db.count("SELECT COUNT(*) FROM lessons l WHERE l.course_id=? AND l.published=true"
          + " AND NOT EXISTS(SELECT 1 FROM lesson_progress p WHERE p.lesson_id=l.id AND p.enrollment_id=?"
          + " AND p.status='COMPLETED')"
          + " AND NOT EXISTS(SELECT 1 FROM lesson_activities a WHERE a.lesson_id=l.id AND a.quiz_id=?"
          + " AND a.status='PUBLISHED')", courseId, enrollmentId, assessment.get("id")) == 0;
      boolean precedingActivitiesDone = db.count("SELECT COUNT(*) FROM lesson_activities target"
          + " JOIN lesson_activities previous ON previous.lesson_id=target.lesson_id"
          + " AND previous.order_index<target.order_index WHERE target.quiz_id=? AND target.status='PUBLISHED'"
          + " AND previous.status='PUBLISHED' AND previous.is_required=true"
          + " AND previous.activity_type NOT IN ('AI_CONVERSATION','AI_ROLEPLAY','PRONUNCIATION')"
          + " AND NOT EXISTS(SELECT 1 FROM activity_progress p WHERE p.user_id=? AND p.activity_id=previous.id"
          + " AND p.status='COMPLETED')", assessment.get("id"), user) == 0;
      boolean assessmentReady = precedingLessonsDone && precedingActivitiesDone;
      String state = passed ? "COMPLETED" : assessmentReady ? "AVAILABLE" : "LOCKED";
      String lockReason = enrollmentId == null ? "ENROLLMENT_REQUIRED"
          : pathLocked ? "PATH_COURSE_LOCKED"
          : !assessmentReady ? "FINAL_ASSESSMENT_LOCKED" : null;
      if (lockReason != null && !passed) state = "LOCKED";
      assessment.put("state", state);
      assessment.put("isEnrolled", enrollmentId != null);
      assessment.put("canAccess", lockReason == null);
      assessment.put("lockReason", lockReason);
      modules.getLast().put("assessment",assessment);
      modules.getLast().put("milestone", Map.of("type","COURSE_ASSESSMENT","state",state));
    }
    return modules;
  }

  private Map<String,Object> pathProgress(long user, List<Map<String,Object>> activePath) {
    List<Long> courseIds = activePath.stream().map(item -> id(item, "id")).toList();
    String placeholders=String.join(",",Collections.nCopies(courseIds.size(),"?"));
    Object[] courseArgs=courseIds.toArray();
    long total=db.count("SELECT count(*) FROM lessons WHERE course_id IN ("+placeholders+") AND published=true",courseArgs);
    long done=db.count("SELECT count(*) FROM lesson_progress p JOIN enrollments e ON e.id=p.enrollment_id"
        + " JOIN lessons l ON l.id=p.lesson_id WHERE e.user_id=? AND e.course_id IN ("+placeholders+")"
        + " AND p.status='COMPLETED' AND l.published=true",prepend(user,courseArgs));
    long inProgress=db.count("SELECT count(*) FROM lesson_progress p JOIN enrollments e ON e.id=p.enrollment_id"
        + " JOIN lessons l ON l.id=p.lesson_id WHERE e.user_id=? AND e.course_id IN ("+placeholders+")"
        + " AND p.status<>'COMPLETED' AND l.published=true",prepend(user,courseArgs));
    long totalCourses = activePath.size();
    long completedCourses = activePath.stream().filter(item -> bool(item.get("courseCompleted"))).count();
    long totalQuizzes = activePath.stream().filter(item -> item.get("finalQuizId") != null).count();
    long passedQuizzes = activePath.stream()
        .filter(item -> item.get("finalQuizId") != null && bool(item.get("finalQuizPassed")))
        .count();
    var out = new LinkedHashMap<String,Object>();
    out.put("totalLessons", total);
    out.put("completedLessons", done);
    out.put("inProgressLessons", inProgress);
    out.put("percentage", total == 0 ? 0L : done * 100 / total);
    out.put("totalCourses", totalCourses);
    out.put("completedCourses", completedCourses);
    out.put("totalQuizzes", totalQuizzes);
    out.put("passedQuizzes", passedQuizzes);
    out.put("allCoursesCompleted", totalCourses > 0 && completedCourses == totalCourses);
    return out;
  }
  private Object[] prepend(Object first,Object[] rest){Object[] values=new Object[rest.length+1];values[0]=first;System.arraycopy(rest,0,values,1,rest.length);return values;}

  private Map<String,Object> emptyProgress(){
    var out = new LinkedHashMap<String,Object>();
    out.put("totalLessons", 0L);
    out.put("completedLessons", 0L);
    out.put("inProgressLessons", 0L);
    out.put("percentage", 0L);
    out.put("totalCourses", 0L);
    out.put("completedCourses", 0L);
    out.put("totalQuizzes", 0L);
    out.put("passedQuizzes", 0L);
    out.put("allCoursesCompleted", false);
    return out;
  }
  private Map<String,Object> course(long id){ var r=db.rows("SELECT id,code,slug,title,title_vi,description,description_vi,level,thumbnail_url,estimated_duration,learning_outcomes,is_free,is_required FROM courses WHERE id=? AND status='PUBLISHED'",id); return r.isEmpty()?null:r.getFirst(); }
  private void ensureRow(long user){ db.update("INSERT IGNORE INTO learning_path_preferences(user_id) VALUES(?)",user); }
  private void score(Map<String,Object> course,String target,List<String> goals) {
    int[] range=range(course);
    int targetIndex=LEVELS.indexOf(target);
    boolean levelMatch=targetIndex>=range[0]&&targetIndex<=range[1];
    int distance=targetIndex<range[0]?range[0]-targetIndex:targetIndex>range[1]?targetIndex-range[1]:0;
    String searchable=searchableText(course);
    int goalScore=0;
    int matchedGoals=0;
    for (int index=0; index<goals.size(); index++) {
      String goal=normalizeGoal(goals.get(index));
      long keywordMatches=GOAL_KEYWORDS.getOrDefault(goal,List.of()).stream()
          .filter(searchable::contains).limit(4).count();
      if (keywordMatches>0) {
        matchedGoals++;
        int goalWeight=index==0?60:25;
        goalScore += goalWeight + (int)(keywordMatches-1)*8;
      }
    }
    boolean prerequisitesSatisfied=db.count("SELECT count(*) FROM lessons l WHERE l.course_id=? AND l.published=true AND NOT EXISTS (SELECT 1 FROM lesson_prerequisites r WHERE r.lesson_id=l.id)",course.get("id"))>0;
    course.put("levelMin",LEVELS.get(range[0]));
    course.put("levelMax",LEVELS.get(range[1]));
    course.put("levelMatch",levelMatch);
    course.put("goalMatch",matchedGoals>0);
    course.put("matchedLearningGoals",matchedGoals);
    course.put("prerequisitesSatisfied",prerequisitesSatisfied);
    course.put("recommendationScore",1000-distance*100+goalScore-(prerequisitesSatisfied?0:40));
    course.put("recommendationReason",levelMatch?(matchedGoals>0?"LEVEL_AND_GOAL_MATCH":"LEVEL_MATCH"):"NEAREST_LEVEL");
  }
  private String searchableText(Map<String,Object> course) {
    return normalizeSearchText(String.join(" ",
        Objects.toString(course.get("title"),""), Objects.toString(course.get("titleVi"),""),
        Objects.toString(course.get("description"),""), Objects.toString(course.get("descriptionVi"),""),
        Objects.toString(course.get("learningOutcomes"),"")));
  }
  private String normalizeGoal(String goal) {
    String normalized=goal==null?"":goal.trim().toLowerCase(Locale.ROOT).replace('-','_').replace(' ','_');
    return GOAL_ALIASES.getOrDefault(normalized,normalized);
  }
  private String normalizeSearchText(String value) {
    String decomposed=Normalizer.normalize(value.toLowerCase(Locale.ROOT),Normalizer.Form.NFD);
    return decomposed.replaceAll("\\p{M}+","").replace('đ','d');
  }
  private static int[] staticRange(Map<String,Object> c) {
    String text = Objects.toString(c.get("level"), "") + " " + Objects.toString(c.get("code"), "") + " " + Objects.toString(c.get("title"), "");
    var m = RANGE.matcher(text);
    if (m.find()) {
      int x = LEVELS.indexOf(m.group(1).toUpperCase(Locale.ROOT));
      int y = LEVELS.indexOf(m.group(2).toUpperCase(Locale.ROOT));
      return new int[]{Math.min(x, y), Math.max(x, y)};
    }
    Object rawLevel = c.get("level");
    String s = rawLevel == null ? null : rawLevel.toString().trim().toUpperCase(Locale.ROOT);
    int i = (s != null && LEVELS.contains(s)) ? LEVELS.indexOf(s) : 0;
    return new int[]{i, i};
  }

  /** A course whose level is outside A1-C2 must not be treated as A1. Courses without a level keep the A1 default. */
  private static boolean supportedLevel(Map<String,Object> c) {
    String level = Objects.toString(c.get("level"), "").trim().toUpperCase(Locale.ROOT);
    return level.isEmpty() || LEVELS.contains(level) || RANGE.matcher(level).find();
  }

  static int courseUnitNumber(Map<String,Object> c) {
    for (String key : List.of("code", "titleVi", "title", "slug")) {
      String text = Objects.toString(c.get(key), "");
      if (text.isBlank()) continue;
      var matcher = UNIT_NUMBER.matcher(text);
      if (matcher.find()) {
        try {
          return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException ignored) {
          // Fall through to other fields
        }
      }
    }
    String combined = Objects.toString(c.get("titleVi"), "") + " " + Objects.toString(c.get("title"), "");
    if (FOUNDATION_HINT.matcher(combined).find()) return 0;
    return Integer.MAX_VALUE;
  }

  /**
   * Lower CEFR level first, then curriculum unit number ("BV-A1-00" / "A2.1" before "A2.2", "A2.10" after "A2.9"),
   * then natural code/title order, then id.
   */
  public static List<Map<String,Object>> sortCoursesInCurriculumOrder(List<Map<String,Object>> courses) {
    var sorted = new ArrayList<>(courses);
    sorted.sort(Comparator.<Map<String,Object>>comparingInt(c -> staticRange(c)[0])
        .thenComparingInt(LearningPathService::courseUnitNumber)
        .thenComparing((a, b) -> naturalCompare(Objects.toString(a.get("code"), ""), Objects.toString(b.get("code"), "")))
        .thenComparing((a, b) -> naturalCompare(Objects.toString(a.get("titleVi"), ""), Objects.toString(b.get("titleVi"), "")))
        .thenComparing((a, b) -> naturalCompare(Objects.toString(a.get("title"), ""), Objects.toString(b.get("title"), "")))
        .thenComparingLong(c -> id(c, "id")));
    return sorted;
  }

  private int[] range(Map<String,Object> c){ return staticRange(c); }

  List<Map<String,Object>> inCourseOrder(List<Map<String,Object>> courses) {
    return sortCoursesInCurriculumOrder(courses);
  }

  /** Compares text with digit runs as numbers, ignoring case. */
  static int naturalCompare(String a, String b) {
    int i = 0, j = 0;
    while (i < a.length() && j < b.length()) {
      char x = a.charAt(i), y = b.charAt(j);
      if (Character.isDigit(x) && Character.isDigit(y)) {
        int si = i, sj = j;
        while (i < a.length() && Character.isDigit(a.charAt(i))) i++;
        while (j < b.length() && Character.isDigit(b.charAt(j))) j++;
        var na = new java.math.BigInteger(a.substring(si, i));
        var nb = new java.math.BigInteger(b.substring(sj, j));
        int cmp = na.compareTo(nb);
        if (cmp != 0) return cmp;
      } else {
        int cmp = Character.compare(Character.toLowerCase(x), Character.toLowerCase(y));
        if (cmp != 0) return cmp;
        i++;
        j++;
      }
    }
    return Integer.compare(a.length() - i, b.length() - j);
  }

  private int[] ordered(String a,String b){int x=LEVELS.indexOf(a),y=LEVELS.indexOf(b);return new int[]{Math.min(x,y),Math.max(x,y)};}
  private String level(Object v){
    if (v == null) return null;
    String s = v.toString().trim().toUpperCase();
    return LEVELS.contains(s) ? s : null;
  }
  private String first(String... values){return Arrays.stream(values).filter(Objects::nonNull).findFirst().orElse(null);}
  private Long nullableId(Object v){return v instanceof Number n?n.longValue():null;}
  private List<String> goals(Object stored,Object fallback){if(stored!=null){var n=db.json(stored);if(n.isArray()){var out=new ArrayList<String>();n.forEach(x->out.add(x.asText()));return out;}}return fallback==null||fallback.toString().isBlank()?List.of():List.of(fallback.toString());}
  @SuppressWarnings("unchecked") private List<String> list(Object v){return v instanceof List<?> l?l.stream().map(Object::toString).toList():List.of();}
  @SuppressWarnings("unchecked") private Map<String,Object> cast(Map<?,?> v){return (Map<String,Object>)v;}
}
