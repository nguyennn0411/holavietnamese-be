package com.sep490.backend.modules.explore.controller.management;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.common.security.ContentPermissions;
import com.sep490.backend.modules.explore.dto.request.LearningContentLinksRequest;
import com.sep490.backend.modules.explore.dto.response.LearningContentLinksResponse;
import com.sep490.backend.modules.explore.service.LearningContentLinkService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/admin/learning-content-links", "/api/content/learning-content-links"})
@RequiredArgsConstructor
public class LearningContentLinkController {
    private final LearningContentLinkService service;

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
