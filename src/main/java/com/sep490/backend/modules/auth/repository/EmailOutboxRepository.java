package com.sep490.backend.modules.auth.repository;

import com.sep490.backend.modules.auth.entity.EmailOutbox;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Truy vấn hàng đợi email (lấy email chờ gửi, dọn bản ghi cũ…).
 */
@Repository
public interface EmailOutboxRepository extends JpaRepository<EmailOutbox, Long> {

    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<EmailOutbox> findByIdempotencyKey(String idempotencyKey);

    @Query("""
            SELECT e.id
            FROM EmailOutbox e
            WHERE e.status = com.sep490.backend.modules.auth.entity.EmailOutboxStatus.PENDING
              AND e.nextAttemptAt <= :now
            ORDER BY e.nextAttemptAt ASC, e.id ASC
            """)
    List<Long> findDueIds(@Param("now") Instant now, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE EmailOutbox e
            SET e.status = com.sep490.backend.modules.auth.entity.EmailOutboxStatus.PROCESSING,
                e.lockedUntil = :lockedUntil,
                e.lockOwner = :lockOwner,
                e.updatedAt = :now
            WHERE e.id = :id
              AND e.status = com.sep490.backend.modules.auth.entity.EmailOutboxStatus.PENDING
              AND e.nextAttemptAt <= :now
            """)
    int claimById(
            @Param("id") Long id,
            @Param("now") Instant now,
            @Param("lockedUntil") Instant lockedUntil,
            @Param("lockOwner") String lockOwner);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE EmailOutbox e
            SET e.status = com.sep490.backend.modules.auth.entity.EmailOutboxStatus.FAILED_PERMANENT,
                e.attemptCount = e.attemptCount + 1,
                e.lockedUntil = NULL,
                e.lockOwner = NULL,
                e.lastError = 'Worker lease expired after max attempts',
                e.updatedAt = :now
            WHERE e.status = com.sep490.backend.modules.auth.entity.EmailOutboxStatus.PROCESSING
              AND e.lockedUntil IS NOT NULL
              AND e.lockedUntil <= :now
              AND (e.attemptCount + 1) >= e.maxAttempts
            """)
    int recoverExhaustedStaleLocks(@Param("now") Instant now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE EmailOutbox e
            SET e.status = com.sep490.backend.modules.auth.entity.EmailOutboxStatus.PENDING,
                e.attemptCount = e.attemptCount + 1,
                e.nextAttemptAt = :now,
                e.lockedUntil = NULL,
                e.lockOwner = NULL,
                e.lastError = 'Worker lease expired; rescheduled for retry',
                e.updatedAt = :now
            WHERE e.status = com.sep490.backend.modules.auth.entity.EmailOutboxStatus.PROCESSING
              AND e.lockedUntil IS NOT NULL
              AND e.lockedUntil <= :now
              AND (e.attemptCount + 1) < e.maxAttempts
            """)
    int recoverRetryableStaleLocks(@Param("now") Instant now);

    @Modifying
    @Query(
            value = """
                    DELETE FROM email_outbox
                    WHERE status IN ('SENT', 'FAILED_PERMANENT', 'CANCELLED')
                      AND updated_at < :cutoff
                    LIMIT :batchSize
                    """,
            nativeQuery = true)
    int deleteExpiredTerminalRows(@Param("cutoff") Timestamp cutoff, @Param("batchSize") int batchSize);
}
