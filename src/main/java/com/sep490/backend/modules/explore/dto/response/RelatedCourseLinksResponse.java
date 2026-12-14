/**
 * Danh sách khóa học liên quan.
 */
package com.sep490.backend.modules.explore.dto.response;

import java.util.List;

/** Danh sach khoa hoc lien quan cua mot noi dung (tach biet lien ket truc tiep cap Course va suy ra tu Lesson). */
public record RelatedCourseLinksResponse(
        String targetType,
        String targetId,
        boolean editable,
        List<Long> courseIds,
        List<CourseLinkSummary> directCourses,
        List<CourseLinkSummary> inferredCourses) {

    /** Tóm tắt một khóa học. */
    public record CourseLinkSummary(
            Long courseId,
            String code,
            String slug,
            String title,
            String titleVi,
            String level,
            String status,
            String thumbnailUrl,
            Integer estimatedDuration,
            String source,
            int lessonCount,
            String lessonTitles) {}
}
