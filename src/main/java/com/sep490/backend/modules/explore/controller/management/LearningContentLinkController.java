package com.sep490.backend.modules.explore.controller.management;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.security.ContentPermissions;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.explore.dto.request.CourseContentLinksRequest;
import com.sep490.backend.modules.explore.dto.request.LearningContentLinksRequest;
import com.sep490.backend.modules.explore.dto.request.RelatedCourseLinksRequest;
import com.sep490.backend.modules.explore.dto.response.CourseContentLinksResponse;
import com.sep490.backend.modules.explore.dto.response.LearningContentLinksResponse;
import com.sep490.backend.modules.explore.dto.response.RelatedCourseLinksResponse;
import com.sep490.backend.modules.explore.service.LearningContentLinkService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * API quản trị liên kết nội dung học giữa điểm đến, văn hóa, từ vựng, khóa học, bài học.
 */
@RestController
@RequestMapping({"/api/admin/learning-content-links", "/api/content/learning-content-links"})
@RequiredArgsConstructor
public class LearningContentLinkController {
    private final LearningContentLinkService service;

    /** Xem / thay liên kết của điểm đến. */
    @GetMapping("/destinations/{destinationId}")
    @PreAuthorize(ContentPermissions.EXPLORE_READ_ACCESS)
    public ApiResponse<LearningContentLinksResponse> destination(
            @PathVariable long destinationId) {
        return ApiResponse.success(service.findDestinationLinks(destinationId));
    }

    @PutMapping("/destinations/{destinationId}")
    @PreAuthorize(ContentPermissions.EXPLORE_MANAGEMENT_ACCESS)
    public ApiResponse<LearningContentLinksResponse> replaceDestination(
            @PathVariable long destinationId,
            @Valid @RequestBody LearningContentLinksRequest request) {
        return ApiResponse.success(service.replaceDestinationLinks(destinationId, request));
    }

    /** Xem / thay khóa học liên quan của điểm đến. */
    @GetMapping("/destinations/{destinationId}/courses")
    @PreAuthorize(ContentPermissions.EXPLORE_READ_ACCESS)
    public ApiResponse<RelatedCourseLinksResponse> destinationCourses(
            @PathVariable long destinationId,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(service.findDestinationCourseLinks(destinationId, principal));
    }

    @PutMapping("/destinations/{destinationId}/courses")
    @PreAuthorize(ContentPermissions.EXPLORE_LINK_ACCESS)
    public ApiResponse<RelatedCourseLinksResponse> replaceDestinationCourses(
            @PathVariable long destinationId,
            @Valid @RequestBody RelatedCourseLinksRequest request,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(
                service.replaceDestinationCourseLinks(destinationId, request, principal));
    }

    /** Xem / thay khóa học liên quan của bài văn hóa. */
    @GetMapping("/culture/{cultureId}/courses")
    @PreAuthorize(ContentPermissions.CULTURE_READ_ACCESS)
    public ApiResponse<RelatedCourseLinksResponse> cultureCourses(
            @PathVariable String cultureId,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(service.findCultureCourseLinks(cultureId, principal));
    }

    @PutMapping("/culture/{cultureId}/courses")
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public ApiResponse<RelatedCourseLinksResponse> replaceCultureCourses(
            @PathVariable String cultureId,
            @Valid @RequestBody RelatedCourseLinksRequest request,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(
                service.replaceCultureCourseLinks(cultureId, request, principal));
    }

    /** Xem / thay khóa học liên quan của từ vựng. */
    @GetMapping("/vocabulary/{vocabularyId}/courses")
    @PreAuthorize(ContentPermissions.VOCABULARY_READ_ACCESS)
    public ApiResponse<RelatedCourseLinksResponse> vocabularyCourses(
            @PathVariable long vocabularyId,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(service.findVocabularyCourseLinks(vocabularyId, principal));
    }

    @PutMapping("/vocabulary/{vocabularyId}/courses")
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    public ApiResponse<RelatedCourseLinksResponse> replaceVocabularyCourses(
            @PathVariable long vocabularyId,
            @Valid @RequestBody RelatedCourseLinksRequest request,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(
                service.replaceVocabularyCourseLinks(vocabularyId, request, principal));
    }

    /** Xem / thay nội dung liên kết của khóa học. */
    @GetMapping("/courses/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN','CONTENT_CREATOR')")
    public ApiResponse<CourseContentLinksResponse> course(
            @PathVariable long courseId,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(service.findCourseLinks(courseId, principal));
    }

    @PutMapping("/courses/{courseId}")
    @PreAuthorize("hasRole('CONTENT_CREATOR')")
    public ApiResponse<CourseContentLinksResponse> replaceCourse(
            @PathVariable long courseId,
            @Valid @RequestBody CourseContentLinksRequest request,
            @AuthenticationPrincipal LearnerPrincipal principal) {
        return ApiResponse.success(service.replaceCourseLinks(courseId, request, principal));
    }

    /** Xem / thay nội dung liên kết của bài học. */
    @GetMapping("/lessons/{lessonId}")
    @PreAuthorize(ContentPermissions.VOCABULARY_READ_ACCESS)
    public ApiResponse<LearningContentLinksResponse> lesson(@PathVariable long lessonId) {
        return ApiResponse.success(service.findLessonLinks(lessonId));
    }

    @PutMapping("/lessons/{lessonId}")
    @PreAuthorize(ContentPermissions.VOCABULARY_WRITE_ACCESS)
    public ApiResponse<LearningContentLinksResponse> replaceLesson(
            @PathVariable long lessonId,
            @Valid @RequestBody LearningContentLinksRequest request) {
        return ApiResponse.success(service.replaceLessonLinks(lessonId, request));
    }
}
