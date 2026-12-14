package com.sep490.backend.modules.learning.progress.repository;
import com.sep490.backend.modules.learning.progress.entity.XpTransaction;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Truy vấn lịch sử XP.
 */
@Repository
public interface XpTransactionRepository extends JpaRepository<XpTransaction, Long> {
    List<XpTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByUser_IdAndEventTypeAndDescription(Long userId, String eventType, String description);

    boolean existsByUserIdAndEventKey(Long userId, String eventKey);

    @Query("SELECT COALESCE(SUM(x.amount), 0) FROM XpTransaction x WHERE x.user.id = :userId AND x.eventType = :eventType AND x.createdAt >= :since")
    int sumAmountByUserIdAndEventTypeSince(@Param("userId") Long userId, @Param("eventType") String eventType, @Param("since") LocalDateTime since);

    @Query("SELECT COALESCE(SUM(x.amount), 0) FROM XpTransaction x WHERE x.user.id = :userId AND x.createdAt >= :since")
    int sumAmountByUserIdSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    @Query("SELECT COALESCE(SUM(x.amount), 0) FROM XpTransaction x")
    long sumTotalAmount();
}
