package com.sep490.backend.modules.ai.service;

import com.sep490.backend.modules.ai.repository.AiSessionRepository;
import com.sep490.backend.modules.learning.progress.port.AiProgressReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Cho module tiến độ đọc số lần nhập vai đã hoàn thành.
 */
@Component
@RequiredArgsConstructor
public class AiProgressReaderAdapter implements AiProgressReader {
    private final AiSessionRepository aiSessionRepository;

    /** Đếm số lần hoàn thành. */
    @Override
    public long countCompletedRoleplays(Long userId) {
        return aiSessionRepository.countByUserIdAndStatus(userId, "COMPLETED");
    }
}
