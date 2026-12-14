package com.sep490.backend.modules.ai.repository;

import com.sep490.backend.modules.ai.entity.AiReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Truy vấn phản hồi AI.
 */
@Repository
public interface AiReviewRepository extends JpaRepository<AiReview, String> {
    List<AiReview> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<AiReview> findAllByOrderByCreatedAtDesc();
    List<AiReview> findByStatusOrderByCreatedAtDesc(String status);
}
