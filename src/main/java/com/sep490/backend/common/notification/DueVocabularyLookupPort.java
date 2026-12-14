/**
 * Cổng tra số từ vựng đến hạn ôn (dùng cho thông báo nhắc ôn tập).
 */
package com.sep490.backend.common.notification;

import java.util.Optional;

/**
 * Cross-module read port providing fresh spaced-repetition due vocabulary counts
 * for pre-send email outbox verification.
 */
public interface DueVocabularyLookupPort {

    record VocabularyDueSnapshot(long dueWords, long totalWords, long masteredWords) {}

    Optional<VocabularyDueSnapshot> findDueSnapshot(long userId);
}
