package com.sep490.backend.modules.explore.entity;

import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.vocabulary.entity.VocabularyWord;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;

import jakarta.persistence.*;

import lombok.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Bảng từ vựng vùng miền.
 */
@Entity
@Table(
        name = "regional_vocabularies",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_regional_vocabulary",
                        columnNames = {"vocabulary_id", "region", "word"}))
@Getter
@Setter
@NoArgsConstructor
public class RegionalVocabulary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vocabulary_id", nullable = false)
    private VocabularyWord vocabulary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VietnamRegion region;

    @Column(nullable = false, length = 200)
    private String word;

    @Column(nullable = false, length = 1000)
    private String meaning;

    @Column(name = "meaning_en", length = 1000)
    private String meaningEn;

    @Column(length = 200)
    private String pronunciation;

    @Column(name = "audio_url", length = 2048)
    private String audioUrl;

    @Column(name = "example_sentence", length = 2000)
    private String exampleSentence;

    @Column(name = "example_sentence_en", length = 2000)
    private String exampleSentenceEn;

    @Column(name = "usage_note", length = 2000)
    private String usageNote;

    @Column(name = "usage_note_en", length = 2000)
    private String usageNoteEn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VocabularyStatus status = VocabularyStatus.DRAFT;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "edit_request_status", length = 20)
    private String editRequestStatus;

    @Column(name = "edit_request_reason", columnDefinition = "TEXT")
    private String editRequestReason;

    @Column(name = "edit_requested_by")
    private Long editRequestedBy;

    @Column(name = "edit_requested_at")
    private Instant editRequestedAt;

    @Column(name = "edit_request_reviewed_by")
    private Long editRequestReviewedBy;

    @Column(name = "edit_request_review_note", columnDefinition = "TEXT")
    private String editRequestReviewNote;

    @Column(name = "edit_request_reviewed_at")
    private Instant editRequestReviewedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
