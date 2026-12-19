package com.sep490.backend.modules.learning.course.entity;
import com.sep490.backend.modules.learning.course.enums.CourseStatus;



import jakarta.persistence.*;
import lombok.*;
/**
 * Bảng khóa học.
 */
@Entity @Table(name = "courses")
@Getter @Setter @NoArgsConstructor
public class CourseJpaEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(length = 80) private String code;
    @Column(length = 200) private String titleVi;
    @Column(length = 1000000) private String descriptionVi;
    @Column(nullable = false, length = 200) private String title;
    @Column(nullable = false, length = 1000000) private String description;
    @Column(length = 2048) private String thumbnailUrl;
    @Column(nullable = false, length = 30) private String level;
    @Column(nullable = false) private int estimatedDuration;
    /** Khóa bắt buộc của cấp độ (học viên phải học để lên cấp). */
    @Column(name = "is_required", nullable = false) private boolean required;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private CourseStatus status;
}
