package com.sep490.backend.modules.learning.importing.dto;
import com.sep490.backend.modules.learning.importing.enums.ImportMode;

import java.util.*;
/**
 * Kết quả kiểm tra/nhập khóa học.
 */
public record CourseImportPreview(String courseCode, ImportMode mode, boolean success,
                                  Map<String, Integer> statistics,
                                  List<CourseImportError> warnings, List<CourseImportError> errors) {
    public CourseImportPreview { statistics = Map.copyOf(statistics); warnings = List.copyOf(warnings); errors = List.copyOf(errors); }
}
