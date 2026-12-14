package com.sep490.backend.modules.learning.progress.repository;
import com.sep490.backend.modules.learning.progress.entity.UserBadge;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Truy vấn huy hiệu đã đạt.
 */
@Repository
public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {
    List<UserBadge> findByUserId(Long userId);
    Optional<UserBadge> findByUserIdAndBadgeId(Long userId, Long badgeId);
    boolean existsByUserIdAndBadgeCode(Long userId, String badgeCode);
}
