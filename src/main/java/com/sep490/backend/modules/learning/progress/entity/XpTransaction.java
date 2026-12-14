package com.sep490.backend.modules.learning.progress.entity;
import com.sep490.backend.modules.auth.entity.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Bảng lịch sử cộng XP.
 */
@Getter
@Setter
@Entity
@Table(name = "xp_transactions")
public class XpTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "amount", nullable = false)
    private Integer amount;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(name = "description", length = 255)
    private String description;

    /** Identity of the rewarded event, unique per user; null when the event has none. */
    @Column(name = "event_key", length = 150)
    private String eventKey;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
