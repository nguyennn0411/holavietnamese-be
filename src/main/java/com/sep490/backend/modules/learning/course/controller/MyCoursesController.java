package com.sep490.backend.modules.learning.course.controller;
import com.sep490.backend.modules.learning.course.service.MyCoursesService;
import com.sep490.backend.modules.learning.course.dto.MyCourseResponse;



import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import lombok.RequiredArgsConstructor;
import com.sep490.backend.common.security.LearnerPrincipal;
/**
 * API khóa học của tôi.
 */
@RestController @RequiredArgsConstructor
public class MyCoursesController {
    private final MyCoursesService courses;
    @GetMapping("/api/me/courses")
    public List<MyCourseResponse> list(@AuthenticationPrincipal LearnerPrincipal user) { return courses.myCourses(user.id()); }
}
