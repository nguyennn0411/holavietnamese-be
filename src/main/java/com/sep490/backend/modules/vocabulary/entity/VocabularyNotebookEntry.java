package com.sep490.backend.modules.vocabulary.entity;

import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.learning.lesson.entity.LessonJpaEntity;

import jakarta.persistence.*;

import lombok.*;

import java.time.Instant;

/**
 * Bảng mục sổ tay của học viên.
 */
@Entity
@Table(
        name = "vocabulary_entries",
        indexes = @Index(name = "idx_vocabulary_user_created", columnList = "user_id,created_at"))
@Getter
@Setter
@NoArgsConstructor
public class VocabularyNotebookEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id")
    private LessonJpaEntity lesson;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_vocabulary_id")
    private VocabularyWord masterVocabulary;

    @Column(nullable = false, length = 200)
    private String word;

    @Column(nullable = false, length = 1000)
    private String meaning;

    @Column(length = 200)
    private String pronunciation;

    @Column(length = 2000)
    private String exampleSentence;

    @Column(length = 2000)
    private String note;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
