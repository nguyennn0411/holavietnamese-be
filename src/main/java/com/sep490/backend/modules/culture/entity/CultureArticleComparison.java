package com.sep490.backend.modules.culture.entity;

import jakarta.persistence.*;

import lombok.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "culture_article_comparisons",
        uniqueConstraints = {
/**
 * Bảng so sánh văn hóa của bài.
 */
            @UniqueConstraint(
                    name = "uk_culture_article_comparisons_pair",
                    columnNames = {"article_id", "compared_article_id"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CultureArticleComparison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "article_id", nullable = false, length = 100)
    private String articleId;

    @Column(name = "compared_article_id", nullable = false, length = 100)
    private String comparedArticleId;

    @Column(name = "topic_vi", length = 255)
    private String topicVi;

    @Column(name = "topic_en", length = 255)
    private String topicEn;

    @Column(name = "note_vi", columnDefinition = "TEXT")
    private String noteVi;

    @Column(name = "note_en", columnDefinition = "TEXT")
    private String noteEn;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private int displayOrder = 1;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
