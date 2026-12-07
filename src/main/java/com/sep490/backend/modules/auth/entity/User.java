package com.sep490.backend.modules.auth.entity;
import com.sep490.backend.common.entity.BaseEntity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "username", length = 254, unique = true)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @ColumnDefault("true")
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    public boolean isEnabled() {
        return Boolean.TRUE.equals(this.enabled);
    }

    @ColumnDefault("'LEARNER'")
    @Column(name = "role", nullable = false, length = 20)
    private String role = "LEARNER";

    public String getRole() {
        return AccountRole.normalizeStored(this.role);
    }

    /**
     * User role assignments must always use the fixed account-role catalogue.
     * Hibernate uses field access, so this guard applies to all application
     * writes without interfering with loading legacy rows before Flyway runs.
     */
    public void setRole(String role) {
        this.role = AccountRole.requireDefined(role);
    }

    public void setRoles(Set<Role> roles) {
        if (roles != null && !roles.isEmpty()) {
            this.setRole(roles.iterator().next().getName());
        }
    }

    @Column(name = "email", length = 254, unique = true, nullable = false)
    private String email;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "country", length = 100)
    private String country;

    /**
     * Ngôn ngữ mẹ đẻ của người học (vd: "en", "ko", "ja", "zh", "fr")
     */
    @Column(name = "native_language", length = 50)
    private String nativeLanguage;

    /**
     * Mục tiêu học tiếng Việt (vd: "travel", "business", "exam_vsl", "daily_communication")
     */
    @Column(name = "learning_goal", length = 255)
    private String learningGoal;

    /**
     * Trình độ mục tiêu theo khung năng lực tiếng Việt (vd: "A1", "A2", "B1", "B2", "C1", "C2")
     */
    @Column(name = "target_level", length = 20)
    private String targetLevel;

    @Column(name = "daily_learning_goal_minutes")
    private Integer dailyLearningGoalMinutes = 15;

    @Column(name = "audio_speed")
    private Double audioSpeed = 1.0;

    @Column(name = "pronunciation_hints_enabled")
    private Boolean pronunciationHintsEnabled = true;

    @Column(name = "auto_translate_enabled")
    private Boolean autoTranslateEnabled = true;

    @Column(name = "notifications_enabled")
    private Boolean notificationsEnabled = true;

    @Column(name = "onboarding_completed")
    private Boolean onboardingCompleted = false;

    @Column(name = "email_verified")
    private Boolean emailVerified = false;

    @Column(name = "email_verification_token", length = 100)
    private String emailVerificationToken;

    @Column(name = "verification_token_expiry")
    private LocalDateTime verificationTokenExpiry;

    @Column(name = "reset_password_otp", length = 10)
    private String resetPasswordOtp;

    @Column(name = "reset_password_otp_expiry")
    private LocalDateTime resetPasswordOtpExpiry;

    @Column(name = "streak_count")
    private Integer streakCount = 0;

    @Column(name = "longest_streak")
    private Integer longestStreak;

    @Column(name = "last_activity_date")
    private LocalDate lastActivityDate;

    @Column(name = "total_xp")
    private Integer totalXp = 0;

    @Column(name = "hearts")
    private Integer hearts = 5;

    @Column(name = "streak_freeze_count")
    private Integer streakFreezeCount = 1;

    @Column(name = "streak_freeze_used_date")
    private LocalDate streakFreezeUsedDate;

    @ColumnDefault("'ACTIVE'")
    @Column(name = "status", length = 20)
    private String status = "ACTIVE";

}
