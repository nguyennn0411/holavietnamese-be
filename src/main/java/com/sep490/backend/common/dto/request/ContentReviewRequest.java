/**
 * Yêu cầu duyệt nội dung: đồng ý (APPROVE) hoặc từ chối (REJECT) kèm ghi chú.
 */
package com.sep490.backend.common.dto.request;

import jakarta.validation.constraints.NotNull;

/** A reviewer may approve pending content or return it to draft. */
public record ContentReviewRequest(@NotNull Decision decision) {
    public enum Decision { APPROVE, REJECT }
}
