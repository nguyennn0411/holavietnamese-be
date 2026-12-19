package com.sep490.backend.modules.vocabulary.entity;

import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "vocabularies",
        indexes = {
/**
 * Bảng từ trong kho từ vựng.
 */
            @Index(name = "idx_vocabularies_word", columnList = "word"),
            @Index(name = "idx_vocabularies_status", columnList = "status"),
            @Index(name = "idx_vocabularies_part_of_speech", columnList = "part_of_speech")
        })
@Getter
@Setter
@NoArgsConstructor
public class VocabularyWord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String word;

    @Column(length = 200)
    private String pronunciation;

    @Column(name = "part_of_speech", nullable = false, length = 40)
    private String partOfSpeech;

    @Column(name = "cefr_level", length = 10)
    private String cefrLevel;

    @Column(length = 100)
    private String topic;

    @Column(name = "search_word", length = 200)
    private String searchWord;

    @Column(name = "source_metadata", columnDefinition = "LONGTEXT")
    private String sourceMetadata;

    @Column(name = "source_raw", columnDefinition = "LONGTEXT")
    private String sourceRaw;

    @Column(name = "lexical_data", columnDefinition = "LONGTEXT")
    private String lexicalData;

    @Column(name = "audio_url", length = 2048)
    private String audioUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VocabularyStatus status = VocabularyStatus.DRAFT;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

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

    @OneToMany(mappedBy = "vocabulary", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC, id ASC")
    @BatchSize(size = 50)
    private List<VocabularyMeaning> meanings = new ArrayList<>();
}
