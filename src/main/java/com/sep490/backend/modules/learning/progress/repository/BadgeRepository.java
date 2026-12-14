package com.sep490.backend.modules.learning.progress.repository;
import com.sep490.backend.modules.learning.progress.entity.Badge;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Truy vấn huy hiệu.
 */
@Repository
public interface BadgeRepository extends JpaRepository<Badge, Long> {
    Optional<Badge> findByCode(String code);
    List<Badge> findByStatus(String status);
}
