package com.sep490.backend.modules.explore.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "destination_landmarks",
        uniqueConstraints = {
/**
 * Bảng địa danh thuộc điểm đến.
 */
            @UniqueConstraint(
                    name = "uk_destination_landmarks_dest_slug",
                    columnNames = {"destination_id", "slug"})
        })
@Getter
@Setter
@NoArgsConstructor
public class DestinationLandmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "destination_id", nullable = false)
    private Long destinationId;

    @Column(nullable = false, length = 180)
    private String slug;

    @Column(name = "name_vi", nullable = false, length = 255)
    private String nameVi;

    @Column(name = "name_en", nullable = false, length = 255)
    private String nameEn;

    @Column(name = "description_vi", columnDefinition = "TEXT")
    private String descriptionVi;

    @Column(name = "description_en", columnDefinition = "TEXT")
    private String descriptionEn;

    @Column(name = "image_url", length = 2048)
    private String imageUrl;

    @Column(name = "image_attribution", length = 500)
    private String imageAttribution;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 1;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
