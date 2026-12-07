package com.sep490.backend.modules.explore.controller;

import com.sep490.backend.common.dto.ApiResponse;
import com.sep490.backend.modules.explore.service.LearnerLearningContextService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/learning-context")
@RequiredArgsConstructor
public class LearnerLearningContextController {
    private final LearnerLearningContextService service;

    @GetMapping("/lessons/{lessonId}")
    public ApiResponse<Map<String, Object>> lesson(@PathVariable long lessonId) {
        return ApiResponse.success(service.forLesson(lessonId));
    }

    @GetMapping("/destinations/{destinationId}/lessons")
    public ApiResponse<List<Map<String, Object>>> destination(@PathVariable long destinationId) {
        return ApiResponse.success(service.lessonsForDestination(destinationId));
    }

    @GetMapping("/destinations/{destinationId}/courses")
    public ApiResponse<List<Map<String, Object>>> destinationCourses(
            @PathVariable long destinationId) {
        return ApiResponse.success(service.coursesForDestination(destinationId));
    }

    @GetMapping("/culture/{cultureId}/lessons")
    public ApiResponse<List<Map<String, Object>>> culture(@PathVariable String cultureId) {
        return ApiResponse.success(service.lessonsForCulture(cultureId));
    }

    @GetMapping("/culture/{cultureId}/courses")
    public ApiResponse<List<Map<String, Object>>> cultureCourses(@PathVariable String cultureId) {
        return ApiResponse.success(service.coursesForCulture(cultureId));
    }

    @GetMapping("/culture/{cultureId}/vocabulary")
    public ApiResponse<List<Map<String, Object>>> cultureVocabulary(@PathVariable String cultureId) {
        return ApiResponse.success(service.vocabularyForCulture(cultureId));
    }

    @GetMapping("/vocabulary/{vocabularyId}/lessons")
    public ApiResponse<List<Map<String, Object>>> vocabulary(@PathVariable long vocabularyId) {
        return ApiResponse.success(service.lessonsForVocabulary(vocabularyId));
    }

    @GetMapping("/vocabulary/{vocabularyId}/courses")
    public ApiResponse<List<Map<String, Object>>> vocabularyCourses(@PathVariable long vocabularyId) {
        return ApiResponse.success(service.coursesForVocabulary(vocabularyId));
    }
}
