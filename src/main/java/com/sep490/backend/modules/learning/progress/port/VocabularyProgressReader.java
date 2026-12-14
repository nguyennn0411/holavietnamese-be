package com.sep490.backend.modules.learning.progress.port;

/**
 * Cổng đọc tiến độ từ vựng.
 */
public interface VocabularyProgressReader {
    int countByUser(Long userId);
}
