package com.sep490.backend.modules.learning.importing.service;
import com.sep490.backend.modules.learning.importing.validator.CourseImportValidator;
import com.sep490.backend.modules.learning.importing.parser.ExcelCourseParser;

import com.sep490.backend.modules.learning.importing.exception.CourseImportRejected;

import com.sep490.backend.modules.learning.importing.dto.CourseImportCommand;
import com.sep490.backend.modules.learning.importing.dto.CourseImportPreview;
import com.sep490.backend.modules.learning.importing.enums.ImportMode;
import com.sep490.backend.modules.learning.importing.repository.CourseImportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/**
 * Nghiệp vụ nhập khóa học từ Excel.
 */
@Service
public class CourseImportService {
    private final ExcelCourseParser parser;
    private final CourseImportValidator validator;
    private final CourseImportRepository repository;
    public CourseImportService(ExcelCourseParser parser, CourseImportValidator validator, CourseImportRepository repository) {
        this.parser = parser; this.validator = validator; this.repository = repository;
    }
    /** Kiểm tra. */
    @Transactional(readOnly = true)
    public CourseImportPreview validate(byte[] bytes, String filename, ImportMode mode) {
        return preview(parser.parse(bytes, filename), mode);
    }
    /** Nhập. */
    @Transactional(rollbackFor = Exception.class)
    public CourseImportPreview importCourse(byte[] bytes, String filename, ImportMode mode) {
        var command = parser.parse(bytes, filename);
        // Serialize updates of an existing course. Unique database keys arbitrate simultaneous creates.
        if (command.courseCode() != null) repository.lockCourse(command.courseCode());
        var preview = preview(command, mode);
        if (!preview.success()) throw new CourseImportRejected(preview);
        repository.save(command);
        return preview;
    }
    private CourseImportPreview preview(CourseImportCommand command, ImportMode mode) {
        var errors = new ArrayList<>(validator.validate(command));
        if (errors.isEmpty()) errors.addAll(repository.validate(command, mode));
        return new CourseImportPreview(command.courseCode(), mode, errors.isEmpty(), command.statistics(), command.warnings(), errors);
    }
}
