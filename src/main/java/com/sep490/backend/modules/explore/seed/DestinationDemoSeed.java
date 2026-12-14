package com.sep490.backend.modules.explore.seed;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.explore.dto.request.DestinationLandmarkRequest;
import com.sep490.backend.modules.explore.dto.request.DestinationRequest;
import com.sep490.backend.modules.explore.repository.DestinationRepository;
import com.sep490.backend.modules.explore.service.DestinationLandmarkService;
import com.sep490.backend.modules.explore.service.DestinationManagementService;

import jakarta.validation.Validator;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Tạo dữ liệu điểm đến mẫu từ file JSON.
 */
@Component
@RequiredArgsConstructor
public class DestinationDemoSeed {

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final DestinationRepository repository;
    private final DestinationManagementService service;
    private final DestinationLandmarkService landmarkService;

    /** Chạy tạo dữ liệu. */
    @Transactional
    public SeedResult seed() throws IOException {
        List<DestinationRequest> destinations;

        try (var input = new ClassPathResource("demo/destinations.json").getInputStream()) {
            destinations =
                    objectMapper.readValue(input, new TypeReference<List<DestinationRequest>>() {});
        }

        if (destinations == null || destinations.isEmpty()) {
            throw new IllegalStateException("File dữ liệu điểm đến đang trống.");
        }

        // Kiem tra toan bo du lieu truoc khi bat dau luu.
        var slugs = new HashSet<String>();

        for (var destination : destinations) {
            if (destination == null) {
                throw new IllegalStateException("File có điểm đến không hợp lệ.");
            }

            var violations = validator.validate(destination);

            if (!violations.isEmpty()) {
                throw new IllegalStateException(
                        "Dữ liệu điểm đến không hợp lệ: "
                                + destination.slug()
                                + " — "
                                + violations);
            }

            String slug = normalizeSlug(destination.slug());

            if (!slugs.add(slug)) {
                throw new IllegalStateException("Slug bị trùng trong file JSON: " + slug);
            }
        }

        int created = 0;
        int preserved = 0;
        var existingBySlug =
                repository.search(null, null, null).stream()
                        .collect(
                                Collectors.toMap(
                                        item -> normalizeSlug(item.getSlug()),
                                        item -> item.getId()));

        Map<String, List<DestinationLandmarkRequest>> defaultLandmarksBySlug =
                loadDefaultLandmarksBySlug();

        for (var destination : destinations) {
            String slug = normalizeSlug(destination.slug());

            // Existing records may have been edited by Admin/Content Creator.
            // The demo file only fills missing destinations and must not replace managed content.
            Long existingId = existingBySlug.get(slug);
            if (existingId != null) {
                preserved++;
            } else {
                var saved = service.create(destination);
                var defaultLandmarks = defaultLandmarksBySlug.get(slug);
                if (saved != null
                        && saved.id() != null
                        && defaultLandmarks != null
                        && !defaultLandmarks.isEmpty()) {
                    landmarkService.syncLandmarks(saved.id(), defaultLandmarks);
                }
                created++;
            }
        }

        return new SeedResult(created, preserved);
    }

    private Map<String, List<DestinationLandmarkRequest>> loadDefaultLandmarksBySlug()
            throws IOException {
        var resource = new ClassPathResource("demo/destination-landmarks.json");
        if (!resource.exists()) {
            return Map.of();
        }
        List<SeedLandmark> items;
        try (var input = resource.getInputStream()) {
            items = objectMapper.readValue(input, new TypeReference<List<SeedLandmark>>() {});
        }
        if (items == null || items.isEmpty()) {
            return Map.of();
        }
        return items.stream()
                .filter(item -> item != null && item.destinationSlug() != null)
                .collect(
                        Collectors.groupingBy(
                                item -> normalizeSlug(item.destinationSlug()),
                                Collectors.mapping(
                                        item ->
                                                new DestinationLandmarkRequest(
                                                        null,
                                                        item.slug(),
                                                        item.nameVi(),
                                                        item.nameEn(),
                                                        item.descriptionVi(),
                                                        item.descriptionEn(),
                                                        item.imageUrl(),
                                                        item.imageAttribution(),
                                                        item.displayOrder()),
                                        Collectors.toList())));
    }

    public record SeedLandmark(
            String destinationSlug,
            String slug,
            String nameVi,
            String nameEn,
            String descriptionVi,
            String descriptionEn,
            String imageUrl,
            String imageAttribution,
            Integer displayOrder) {}

    public record SeedResult(int created, int updated) {}

    private static String normalizeSlug(String slug) {
        return slug.trim().toLowerCase(Locale.ROOT);
    }
}
