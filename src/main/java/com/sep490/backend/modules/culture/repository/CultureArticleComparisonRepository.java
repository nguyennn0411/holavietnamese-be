package com.sep490.backend.modules.culture.repository;

import com.sep490.backend.modules.culture.entity.CultureArticleComparison;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Truy vấn mục so sánh.
 */
public interface CultureArticleComparisonRepository
        extends JpaRepository<CultureArticleComparison, Long> {

    List<CultureArticleComparison> findByArticleIdOrderByDisplayOrderAscIdAsc(String articleId);

    void deleteByArticleId(String articleId);
}
