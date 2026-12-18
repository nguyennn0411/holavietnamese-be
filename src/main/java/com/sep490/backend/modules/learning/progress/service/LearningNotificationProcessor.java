package com.sep490.backend.modules.learning.progress.service;

import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationProperties;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.path.service.LearningPathAssessmentService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tạo thông báo từ sự kiện học tập (hoàn thành bài, khóa, đạt huy hiệu…).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LearningNotificationProcessor {

    static final Set<String> SUPPORTED_EVENT_TYPES = Set.of(
            "COURSE_ENROLLED",
            "COURSE_COMPLETED",
            "LESSON_COMPLETED",
            "QUIZ_PASSED",
            "QUIZ_PERFECT_SCORE");

    private final ContentStore db;
    private final NotificationPort notifications;
    private final NotificationProperties properties;
    private final Clock clock;
    private final AchievementService achievementService;
    private final UserRepository userRepository;
    private final LearningPathAssessmentService learningPathAssessments;

    /** Xử lý một sự kiện. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void process(String eventKey) {
        if (!properties.isEnabled()) {
            return;
        }

        var rows = db.rows(
                "SELECT event_key,event_type,user_id,entity_id FROM learning_events"
                        + " WHERE event_key=? AND delivered_at IS NULL FOR UPDATE",
                eventKey);
        if (rows.isEmpty()) {
            return;
        }

        Map<String, Object> event = rows.getFirst();
        String eventType = String.valueOf(event.get("eventType"));
        if (!SUPPORTED_EVENT_TYPES.contains(eventType)) {
            return;
        }

        long userId = ContentStore.id(event, "userId");

        notificationFor(event, eventKey).ifPresent(candidate -> notifications.sendOnce(
                userId, candidate.message(), candidate.eventKey()));

        // Evaluate achievement badges linked to learning events
        evaluateBadgesForEvent(eventType, userId);

        // Khóa cuối cùng của lộ trình vừa xong (hoặc vừa đạt bài kiểm tra cuối khóa): báo đã học hết lộ trình.
        if ("COURSE_COMPLETED".equals(eventType) || "QUIZ_PASSED".equals(eventType)) {
            learningPathAssessments.notifyIfAllPathCoursesCompleted(userId);
        }

        db.update(
                "UPDATE learning_events SET delivered_at=? WHERE event_key=? AND delivered_at IS NULL",
                Timestamp.from(clock.instant()),
                eventKey);
    }

    private void evaluateBadgesForEvent(String eventType, long userId) {
        try {
            userRepository.findById(userId).ifPresent(user -> {
                if ("LESSON_COMPLETED".equals(eventType)) {
                    int completedLessons = (int) db.count(
                            "SELECT count(DISTINCT entity_id) FROM learning_events WHERE user_id=? AND event_type='LESSON_COMPLETED'",
                            userId);
                    achievementService.checkAndAwardBadges(user, "LESSON_COMPLETED", completedLessons);
                } else if ("QUIZ_PASSED".equals(eventType) || "QUIZ_PERFECT_SCORE".equals(eventType)) {
                    int perfectQuizzes = (int) db.count(
                            "SELECT count(DISTINCT entity_id) FROM learning_events WHERE user_id=? AND event_type='QUIZ_PERFECT_SCORE'",
                            userId);
                    achievementService.checkAndAwardBadges(user, "QUIZ_PERFECT", perfectQuizzes);
                }
            });
        } catch (Exception e) {
            log.warn("Lỗi khi kiểm tra huy hiệu sau sự kiện {}: {}", eventType, e.getMessage());
        }
    }

    private Optional<NotificationCandidate> notificationFor(
            Map<String, Object> event, String eventKey) {
        String type = String.valueOf(event.get("eventType"));
        long userId = ContentStore.id(event, "userId");
        long entityId = ContentStore.id(event, "entityId");

        return switch (type) {
            case "COURSE_ENROLLED" -> courseMessage(
                    entityId,
                    "Đăng ký khóa học thành công",
                    title -> "Bạn đã đăng ký khóa học \"" + title + "\".",
                    "Course enrollment successful",
                    title -> "You enrolled in the course \"" + title + "\".",
                    NotificationType.COURSE,
                    NotificationEventCode.LEARNING_COURSE_ENROLLED).map(message -> candidate(message, eventKey));
            case "COURSE_COMPLETED" -> courseMessage(
                    entityId,
                    "Chúc mừng bạn đã hoàn thành khóa học!",
                    title -> "Bạn đã hoàn thành khóa học \"" + title + "\".",
                    "Congratulations on completing the course!",
                    title -> "You completed the course \"" + title + "\".",
                    NotificationType.ACHIEVEMENT,
                    NotificationEventCode.LEARNING_COURSE_COMPLETED).map(message -> candidate(message, eventKey));
            case "LESSON_COMPLETED" -> lessonMessage(userId, entityId)
                    .map(message -> candidate(message, eventKey));
            case "QUIZ_PASSED" -> {
                boolean perfect = eventExists("QUIZ_PERFECT_SCORE", userId, entityId);
                String notificationKey = perfect
                        ? learningEventKey("QUIZ_PERFECT_SCORE", userId, entityId)
                        : eventKey;
                yield quizMessage(userId, entityId, perfect)
                        .map(message -> candidate(message, notificationKey));
            }
            // Both events share the perfect-score key when the first passing attempt is perfect.
            // A later perfect retry has a new key beside the already delivered QUIZ_PASSED key.
            case "QUIZ_PERFECT_SCORE" -> quizMessage(userId, entityId, true)
                    .map(message -> candidate(message, eventKey));
            default -> {
                log.debug("Không có mẫu thông báo cho learning event {}", type);
                yield Optional.empty();
            }
        };
    }

    private Optional<NotificationMessage> courseMessage(
            long courseId,
            String title,
            java.util.function.Function<String, String> message,
            String titleEn,
            java.util.function.Function<String, String> messageEn,
            NotificationType type,
            NotificationEventCode eventCode) {
        var courses = db.rows("SELECT title FROM courses WHERE id=?", courseId);
        if (courses.isEmpty()) {
            return Optional.empty();
        }
        String courseTitle = String.valueOf(courses.getFirst().get("title"));
        return Optional.of(NotificationMessage.standard(
                title, message.apply(courseTitle), type, "/learn/" + courseId)
                .withEnglish(titleEn, messageEn.apply(courseTitle))
                .withEvent(eventCode));
    }

    private Optional<NotificationMessage> lessonMessage(long userId, long lessonId) {
        var lessons = db.rows(
                "SELECT l.title,l.course_id FROM lessons l WHERE l.id=?",
                lessonId);
        if (lessons.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> lesson = lessons.getFirst();
        long courseId = ContentStore.id(lesson, "courseId");
        if (eventExists("COURSE_COMPLETED", userId, courseId)) {
            return Optional.empty();
        }
        return Optional.of(NotificationMessage.standard(
                "Hoàn thành bài học",
                "Bạn đã hoàn thành bài \"" + lesson.get("title") + "\".",
                NotificationType.LESSON,
                "/learn/" + courseId + "/lesson/" + lessonId)
                .withEnglish(
                        "Lesson completed",
                        "You completed the lesson \"" + lesson.get("title") + "\".")
                .withEvent(NotificationEventCode.LEARNING_LESSON_COMPLETED));
    }

    private Optional<NotificationMessage> quizMessage(
            long userId, long quizId, boolean perfect) {
        var quizzes = db.rows(
                "SELECT title,course_id,lesson_id FROM quizzes WHERE id=?",
                quizId);
        if (quizzes.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> quiz = quizzes.getFirst();
        Long courseId = nullableId(quiz.get("courseId"));
        Long lessonId = nullableId(quiz.get("lessonId"));
        if (courseId != null && eventExists("COURSE_COMPLETED", userId, courseId)) {
            return Optional.empty();
        }
        if (lessonId != null && eventExists("LESSON_COMPLETED", userId, lessonId)) {
            return Optional.empty();
        }

        String message = perfect
                ? "Bạn đã đạt điểm tuyệt đối ở bài kiểm tra \"" + quiz.get("title") + "\"."
                : "Bạn đã vượt qua bài kiểm tra \"" + quiz.get("title") + "\".";
        String link = courseId == null ? "/quizzes/" + quizId : "/learn/" + courseId;
        return Optional.of(NotificationMessage.standard(
                perfect ? "Điểm tuyệt đối!" : "Đã vượt qua bài kiểm tra",
                message,
                perfect ? NotificationType.ACHIEVEMENT : NotificationType.QUIZ,
                link).withEnglish(
                perfect ? "Perfect score!" : "Quiz passed",
                perfect
                        ? "You got a perfect score on the quiz \"" + quiz.get("title") + "\"."
                        : "You passed the quiz \"" + quiz.get("title") + "\".")
                .withEvent(perfect
                        ? NotificationEventCode.LEARNING_QUIZ_PERFECT
                        : NotificationEventCode.LEARNING_QUIZ_PASSED));
    }

    private boolean eventExists(String eventType, long userId, long entityId) {
        return db.count(
                "SELECT count(*) FROM learning_events WHERE event_type=? AND user_id=? AND entity_id=?",
                eventType,
                userId,
                entityId) > 0;
    }

    private Long nullableId(Object value) {
        return value instanceof Number number ? number.longValue() : null;
    }

    private NotificationCandidate candidate(NotificationMessage message, String eventKey) {
        return new NotificationCandidate(message, eventKey);
    }

    private String learningEventKey(String eventType, long userId, long entityId) {
        return eventType + ":" + userId + ":" + entityId;
    }

    /** Thông báo dự kiến gửi. */
    private record NotificationCandidate(NotificationMessage message, String eventKey) {}
}
