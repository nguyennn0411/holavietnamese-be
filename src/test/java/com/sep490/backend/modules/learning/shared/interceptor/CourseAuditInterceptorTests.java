package com.sep490.backend.modules.learning.shared.interceptor;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Kiem tra anh xa audit log cho cac API lien ket cap khoa hoc. */
class CourseAuditInterceptorTests {

    @Test
    void actionForRecognizesAllCourseLevelLearningContentLinkUpdates() {
        assertThat(CourseAuditInterceptor.actionFor("PUT", "/api/content/learning-content-links/courses/12"))
                .isEqualTo("UPDATE_COURSE_CONTENT_LINKS");
        assertThat(CourseAuditInterceptor.actionFor("PUT", "/api/admin/learning-content-links/courses/12"))
                .isEqualTo("UPDATE_COURSE_CONTENT_LINKS");
        assertThat(CourseAuditInterceptor.actionFor("PUT", "/api/content/learning-content-links/destinations/5/courses"))
                .isEqualTo("UPDATE_DESTINATION_COURSE_LINKS");
        assertThat(CourseAuditInterceptor.actionFor("PUT", "/api/content/learning-content-links/culture/ha-noi_ca-phe/courses"))
                .isEqualTo("UPDATE_CULTURE_COURSE_LINKS");
        assertThat(CourseAuditInterceptor.actionFor("PUT", "/api/content/learning-content-links/vocabulary/99/courses"))
                .isEqualTo("UPDATE_VOCABULARY_COURSE_LINKS");
        assertThat(CourseAuditInterceptor.actionFor("GET", "/api/content/learning-content-links/courses/12"))
                .isNull();
    }
}
