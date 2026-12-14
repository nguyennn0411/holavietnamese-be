package com.sep490.backend.modules.learning.importing.controller;


import com.sep490.backend.modules.learning.importing.dto.CourseImportPreview;
import com.sep490.backend.modules.learning.importing.enums.ImportMode;
import com.sep490.backend.modules.learning.importing.service.CourseImportService;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

/**
 * API nhập khóa học từ Excel.
 */
@RestController
@RequestMapping({"/api/admin/courses/import", "/api/content/courses/import"})
@PreAuthorize("hasRole('ADMIN')")
public class CourseImportController {
    private final CourseImportService service;
    public CourseImportController(CourseImportService service) {
        this.service = service;
    }
    /** Kiểm tra file. */
    @PostMapping(value = "/validate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CourseImportPreview validate(@RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "CREATE_ONLY") ImportMode importMode) throws IOException {
        return service.validate(file.getBytes(), file.getOriginalFilename(), importMode);
    }
    /** Nhập khóa học. */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CourseImportPreview importCourse(@RequestParam("file") MultipartFile file,
            @RequestParam ImportMode importMode) throws IOException {
        return service.importCourse(file.getBytes(), file.getOriginalFilename(), importMode);
    }
}
