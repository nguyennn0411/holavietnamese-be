package com.sep490.backend.modules.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "notifications",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_notification_user_event",
                columnNames = {"user_id", "event_key"}))
/**
 * Bảng thông báo của người dùng.
 */
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    /** English title, shown when the user reads Hola Vietnamese in English. */
    @Column(name = "title_en", length = 200)
    private String titleEn;

    @Column(name = "message_en", columnDefinition = "TEXT")
    private String messageEn;

    @Column(name = "type", length = 50)
    private String type = "SYSTEM";

    @Column(name = "link_url", length = 500)
    private String linkUrl;

    /** Optional idempotency key of the domain/outbox event that created this notification. */
    @Column(name = "event_key", length = 200)
    private String eventKey;

    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
