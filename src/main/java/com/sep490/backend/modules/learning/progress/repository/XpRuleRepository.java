package com.sep490.backend.modules.learning.progress.repository;
import com.sep490.backend.modules.learning.progress.entity.XpRule;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Truy vấn quy tắc XP.
 */
@Repository
public interface XpRuleRepository extends JpaRepository<XpRule, Long> {
    Optional<XpRule> findByEventType(String eventType);
}
