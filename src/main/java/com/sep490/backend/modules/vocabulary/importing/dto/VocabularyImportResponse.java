package com.sep490.backend.modules.vocabulary.importing.dto;

import java.time.Instant;
import java.util.*;

/**
 * Kết quả một lần nhập (dòng, lỗi, tổng hợp).
 */
public record VocabularyImportResponse(
        String id,
        String module,
        String filename,
        Long actorId,
        String actorName,
        String status,
        int totalRows,
        int validRows,
        int errorRows,
        int importedRows,
        int failedRows,
        boolean canConfirm,
        boolean success,
        Instant createdAt,
        Instant completedAt,
        List<Row> rows,
        List<Error> errors,
        Map<String, Object> summary) {
    /** Một dòng. */
    public record Row(int rowNumber, Map<String, String> values) {}

    /** Một lỗi. */
    public record Error(String sheet, int row, String column, String message) {}

    /** Loại nội dung nhập. */
    public record Type(
            String id,
            String label,
            String sheet,
            List<String> columns,
            List<String> requiredColumns,
            String format,
            String description) {
        public Type(
                String id,
                String label,
                String sheet,
                List<String> columns,
                List<String> requiredColumns) {
            this(id, label, sheet, columns, requiredColumns, "xlsx", "");
        }
    }
}
