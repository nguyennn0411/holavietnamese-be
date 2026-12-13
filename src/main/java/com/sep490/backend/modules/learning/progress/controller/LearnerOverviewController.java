package com.sep490.backend.modules.learning.progress.controller;
import com.sep490.backend.modules.learning.course.service.MyCoursesService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;



import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.modules.auth.repository.UserRepository;
import java.time.LocalDate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Adapter for Huy's learner dashboard, backed by Member 2 learning records. */
@RestController
@RequiredArgsConstructor
public class LearnerOverviewController {
    private final MyCoursesService courses;
    private final ContentStore db;
    private final com.sep490.backend.modules.learning.progress.service.UserProgressService userProgress;
    private final UserRepository userRepository;
    private final com.sep490.backend.modules.learning.progress.service.StudyTimeService studyTime;
    private final com.sep490.backend.modules.learning.progress.service.LearningCalendar calendar;

    @GetMapping("/api/users/progress")
    @Transactional(readOnly = true)
    public ApiResponse<Map<String, Object>> overview(@AuthenticationPrincipal LearnerPrincipal user) {
        var enrolled = courses.myCourses(user.id());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("enrolledCourses", enrolled.stream().map(c -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", c.courseId()); row.put("title", c.title());
            row.put("image", c.thumbnailUrl()); row.put("progress", c.progressPercentage());
            row.put("status", c.status());
            row.put("nextLesson", c.status() == com.sep490.backend.modules.learning.course.enums.EnrollmentStatus.COMPLETED ? "Đã hoàn thành" : "Chọn bài học trong khóa");
            return row;
        }).toList());
        result.put("completedLessons", enrolled.stream().mapToInt(c -> c.completedLessons()).sum());
        result.put("savedVocabCount", db.count("SELECT COUNT(*) FROM vocabulary_entries WHERE user_id=?", user.id()));
        result.put("recentVocab", db.rows("SELECT word AS vi,meaning AS en FROM vocabulary_entries WHERE user_id=? ORDER BY created_at DESC,id DESC LIMIT 6", user.id()));
        result.put("quizHistory", db.rows("SELECT id,quiz_title AS quiz_name,percentage AS score,submitted_at AS date,passed FROM quiz_attempts WHERE user_id=? AND submitted_at IS NOT NULL ORDER BY submitted_at DESC,id DESC LIMIT 50", user.id()));
        result.put("currentLesson", null);
        var summary = userProgress.getUserProgress();
        int streak = summary.getStreakCount() != null ? summary.getStreakCount() : 0;
        int completedLessons = enrolled.stream().mapToInt(c -> c.completedLessons()).sum();
        int savedVocab = (int) db.count("SELECT COUNT(*) FROM vocabulary_entries WHERE user_id=?", user.id());
        int hearts = summary.getHearts() != null ? summary.getHearts() : 5;
        boolean hasCheckedInToday = Boolean.TRUE.equals(summary.getHasCheckedInToday());

        int dailyGoal = summary.getDailyGoalMinutes() != null ? summary.getDailyGoalMinutes() : 15;
        // Real study time (study_time_daily), reported by the web app while the learner studies.
        var time = studyTime.summary(user.id());
        int masteredWords = (int) db.count("SELECT COUNT(*) FROM vocabulary_entries ve"
                + " JOIN vocabulary_review_states vrs ON vrs.vocabulary_entry_id = ve.id"
                + " WHERE ve.user_id=? AND vrs.repetition_count >= 3", user.id());
        var learner = userRepository.findById(user.id()).orElse(null);
        int longestStreak = Math.max(streak,
                learner != null && learner.getLongestStreak() != null ? learner.getLongestStreak() : 0);

        result.put("totalTimeMinutes", time.get("totalTimeMinutes"));
        result.put("todayMinutes", time.get("todayMinutes"));
        result.put("masteredWords", masteredWords);
        result.put("currentStreak", streak);
        result.put("streakCount", streak);
        result.put("longestStreak", longestStreak);
        result.put("totalXp", summary.getTotalXp());
        result.put("hearts", hearts);
        result.put("maxHearts", 5);
        result.put("hasCheckedInToday", hasCheckedInToday);
        result.put("level", summary.getLevelTitle());
        result.put("nextLevelXp", summary.getNextLevelRequiredXp());
        result.put("dailyGoalMinutes", dailyGoal);
        result.put("weeklyActivity", time.get("weeklyActivity"));
        result.put("recentActivities", summary.getRecentXpTransactions());
        result.put("lastActivityDate", summary.getLastActivityDate());
        result.put("recentXpTransactions", summary.getRecentXpTransactions());
        result.put("completedLessonsCount", completedLessons);
        result.put("learnedVocabulariesCount", savedVocab);

        // Level details
        result.put("currentLevel", summary.getCurrentLevel());
        result.put("levelTitle", summary.getLevelTitle());
        result.put("levelTitleEn", summary.getLevelTitleEn());
        result.put("currentLevelMinXp", summary.getCurrentLevelMinXp());
        result.put("nextLevelRequiredXp", summary.getNextLevelRequiredXp());
        result.put("levelProgressPercent", summary.getLevelProgressPercent());

        // Streak freeze & daily goal
        result.put("streakFreezeCount", summary.getStreakFreezeCount());
        result.put("streakFreezeUsedDate", summary.getStreakFreezeUsedDate());
        result.put("dailyGoalXp", summary.getDailyGoalXp());
        result.put("xpEarnedToday", summary.getXpEarnedToday());
        result.put("dailyGoalProgressPercent", summary.getDailyGoalProgressPercent());
        result.put("isDailyGoalCompleted", summary.getIsDailyGoalCompleted());

        return ApiResponse.<Map<String, Object>>builder().result(result).build();
    }

    /** The web app reports active study seconds (about every 30 seconds) while the learner studies. */
    @PostMapping("/api/users/study-time")
    public ApiResponse<Map<String, Object>> recordStudyTime(
            @AuthenticationPrincipal LearnerPrincipal principal,
            @RequestBody Map<String, Object> body) {
        int seconds = body.get("seconds") instanceof Number num ? num.intValue() : 0;
        String source = body.get("source") == null ? null : String.valueOf(body.get("source"));
        return ApiResponse.<Map<String, Object>>builder()
                .result(studyTime.record(principal.id(), source, seconds))
                .build();
    }

    @PostMapping("/api/users/checkin")
    @Transactional
    public ApiResponse<Map<String, Object>> checkIn(@AuthenticationPrincipal LearnerPrincipal principal) {
        var user = userRepository.findById(principal.id())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        LocalDate today = calendar.today();
        boolean alreadyCheckedIn = today.equals(user.getLastActivityDate());

        if (!alreadyCheckedIn) {
            userProgress.awardXp(user, "DAILY_CHECKIN", 10, "Điểm danh hàng ngày", today.toString());
            user = userRepository.findById(principal.id()).orElse(user);
            if (user.getHearts() == null || user.getHearts() < 5) {
                user.setHearts(Math.min(5, (user.getHearts() != null ? user.getHearts() : 4) + 1));
                userRepository.save(user);
            }
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("hasCheckedInToday", true);
        res.put("streakCount", user.getStreakCount() != null ? user.getStreakCount() : 1);
        res.put("totalXp", user.getTotalXp() != null ? user.getTotalXp() : 0);
        res.put("hearts", user.getHearts() != null ? user.getHearts() : 5);
        res.put("streakFreezeCount", user.getStreakFreezeCount() != null ? user.getStreakFreezeCount() : 1);
        res.put("alreadyCheckedIn", alreadyCheckedIn);

        return ApiResponse.<Map<String, Object>>builder().result(res).build();
    }

    @PostMapping("/api/users/xp/award")
    @Transactional
    public ApiResponse<Map<String, Object>> awardXp(
            @AuthenticationPrincipal LearnerPrincipal principal,
            @RequestBody Map<String, Object> body) {
        var user = userRepository.findById(principal.id())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        int amount = body.get("amount") instanceof Number num ? num.intValue() : 10;
        String eventType = String.valueOf(body.getOrDefault("eventType", "LESSON_COMPLETED"));
        String description = String.valueOf(body.getOrDefault("description", "Hoàn thành bài học"));

        // Optional: a client that sends the same eventId again is rewarded only once.
        String eventId = body.get("eventId") == null ? null : String.valueOf(body.get("eventId"));
        if (eventId != null && eventId.length() > 99)
            throw com.sep490.backend.common.exception.ContentException.invalid("eventId is too long.");

        userProgress.awardXp(user, eventType, amount, description, eventId);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("totalXp", user.getTotalXp() != null ? user.getTotalXp() : 0);
        res.put("streakCount", user.getStreakCount() != null ? user.getStreakCount() : 1);
        res.put("hearts", user.getHearts() != null ? user.getHearts() : 5);
        res.put("streakFreezeCount", user.getStreakFreezeCount() != null ? user.getStreakFreezeCount() : 1);
        res.put("hasCheckedInToday", true);

        return ApiResponse.<Map<String, Object>>builder().result(res).build();
    }

    @PutMapping("/api/users/hearts")
    @Transactional
    public ApiResponse<Map<String, Object>> updateHearts(
            @AuthenticationPrincipal LearnerPrincipal principal,
            @RequestBody Map<String, Object> body) {
        var user = userRepository.findById(principal.id())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        int hearts = body.get("hearts") instanceof Number num ? num.intValue() : 5;
        user.setHearts(Math.max(0, Math.min(5, hearts)));
        userRepository.save(user);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("hearts", user.getHearts());

        return ApiResponse.<Map<String, Object>>builder().result(res).build();
    }
}
