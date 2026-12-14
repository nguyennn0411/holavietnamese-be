package com.sep490.backend.modules.learning.importing.dto;

/**
 * Một lỗi nhập (sheet, dòng, cột, giá trị, thông báo).
 */
public record CourseImportError(String sheet, int row, String column, String value, String message) {}
