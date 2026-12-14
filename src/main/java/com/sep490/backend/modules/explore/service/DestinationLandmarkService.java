package com.sep490.backend.modules.explore.service;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.explore.dto.request.DestinationLandmarkRequest;
import com.sep490.backend.modules.explore.dto.response.DestinationLandmarkResponse;
import com.sep490.backend.modules.explore.entity.DestinationLandmark;
import com.sep490.backend.modules.explore.repository.DestinationLandmarkRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ địa danh của điểm đến.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DestinationLandmarkService {

    private static final int MAX_IMAGE_URL_LENGTH = 2048;
    private static final int MAX_SLUG_LENGTH = 180;

    private final DestinationLandmarkRepository repository;

    /** Danh sách địa danh. */
    public List<DestinationLandmarkResponse> listByDestinationId(Long destinationId) {
        return repository.findByDestinationIdOrderByDisplayOrderAscIdAsc(destinationId).stream()
                .map(DestinationLandmarkService::toResponse)
                .toList();
    }

    /**
     * Upsert landmarks for a destination. If {@code requests} is null, leaves existing landmarks
     * untouched (backward compatibility). If {@code requests} is empty, removes all landmarks.
     */
    @Transactional
    public List<DestinationLandmarkResponse> syncLandmarks(
            Long destinationId, List<DestinationLandmarkRequest> requests) {
        if (requests == null) {
            return listByDestinationId(destinationId);
        }

        List<DestinationLandmark> existing =
                repository.findByDestinationIdOrderByDisplayOrderAscIdAsc(destinationId);
        Map<Long, DestinationLandmark> existingById =
                existing.stream()
                        .collect(Collectors.toMap(DestinationLandmark::getId, item -> item));

        // Validate all items before mutating anything.
        Set<Long> seenIds = new HashSet<>();
        for (DestinationLandmarkRequest req : requests) {
            if (req == null) {
                throw new LearningException(
                        LearningException.Kind.INVALID, "Địa danh không được để trống.");
            }
            if (isBlank(req.nameVi()) || isBlank(req.nameEn())) {
                throw new LearningException(
                        LearningException.Kind.INVALID,
                        "Tên địa danh tiếng Việt và tiếng Anh là bắt buộc.");
            }
            validateImageUrl(req.imageUrl());

            if (req.id() != null) {
                if (!seenIds.add(req.id())) {
                    throw new LearningException(
                            LearningException.Kind.INVALID,
                            "Danh sách địa danh chứa ID bị trùng: " + req.id());
                }
                if (!existingById.containsKey(req.id())) {
                    throw new LearningException(
                            LearningException.Kind.INVALID,
                            "Địa danh ID " + req.id() + " không thuộc điểm đến này.");
                }
            }
        }

        // Delete removed landmarks first and flush so unique (destination_id, slug) won't collide.
        List<DestinationLandmark> toDelete =
                existing.stream().filter(item -> !seenIds.contains(item.getId())).toList();
        if (!toDelete.isEmpty()) {
            repository.deleteAll(toDelete);
            repository.flush();
        }

        // Track used slugs for this destination to guarantee uniqueness.
        Set<String> usedSlugs = new HashSet<>();
        List<DestinationLandmark> toSave = new ArrayList<>(requests.size());

        for (int i = 0; i < requests.size(); i++) {
            DestinationLandmarkRequest req = requests.get(i);
            int order =
                    (req.displayOrder() != null && req.displayOrder() > 0)
                            ? req.displayOrder()
                            : (i + 1);

            DestinationLandmark entity;
            String baseSlug;
            if (req.id() != null) {
                entity = existingById.get(req.id());
                baseSlug =
                        !isBlank(req.slug())
                                ? slugify(req.slug())
                                : entity.getSlug();
            } else {
                entity = new DestinationLandmark();
                entity.setDestinationId(destinationId);
                String slugSource =
                        !isBlank(req.slug())
                                ? req.slug()
                                : (!isBlank(req.nameEn()) ? req.nameEn() : req.nameVi());
                baseSlug = slugify(slugSource);
            }

            String uniqueSlug = ensureUniqueSlug(baseSlug, usedSlugs);
            usedSlugs.add(uniqueSlug);

            entity.setSlug(uniqueSlug);
            entity.setNameVi(req.nameVi().trim());
            entity.setNameEn(req.nameEn().trim());
            entity.setDescriptionVi(trimToNull(req.descriptionVi()));
            entity.setDescriptionEn(trimToNull(req.descriptionEn()));
            entity.setImageUrl(trimToNull(req.imageUrl()));
            entity.setImageAttribution(trimToNull(req.imageAttribution()));
            entity.setDisplayOrder(order);
            toSave.add(entity);
        }

        repository.saveAllAndFlush(toSave);
        return listByDestinationId(destinationId);
    }

    /** Validates imageUrl when non-blank: http/https scheme only, no userinfo, length <= 2048. */
    public static void validateImageUrl(String rawUrl) {
        String url = trimToNull(rawUrl);
        if (url == null) {
            return;
        }
        if (url.length() > MAX_IMAGE_URL_LENGTH) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "URL ảnh địa danh vượt quá giới hạn " + MAX_IMAGE_URL_LENGTH + " ký tự.");
        }
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.startsWith("javascript:")
                || lower.startsWith("data:")
                || lower.startsWith("file:")
                || lower.startsWith("blob:")) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "URL ảnh địa danh không được sử dụng giao thức không an toàn.");
        }
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "URL ảnh địa danh không hợp lệ.");
        }
        String scheme = uri.getScheme();
        if (scheme == null
                || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "URL ảnh địa danh phải sử dụng giao thức http hoặc https.");
        }
        if (uri.getUserInfo() != null || uri.getRawUserInfo() != null) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "URL ảnh địa danh không được chứa thông tin đăng nhập (userinfo).");
        }
        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "URL ảnh địa danh thiếu tên miền hợp lệ.");
        }
    }

    /** Entity → DTO. */
    public static DestinationLandmarkResponse toResponse(DestinationLandmark entity) {
        return new DestinationLandmarkResponse(
                entity.getId(),
                entity.getSlug(),
                entity.getNameVi(),
                entity.getNameEn(),
                entity.getDescriptionVi(),
                entity.getDescriptionEn(),
                entity.getImageUrl(),
                entity.getImageAttribution(),
                entity.getDisplayOrder());
    }

    static String slugify(String input) {
        if (input == null) {
            return "landmark";
        }
        String normalized =
                Normalizer.normalize(input.trim(), Normalizer.Form.NFD)
                        .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                        .replace('đ', 'd')
                        .replace('Đ', 'D')
                        .toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9]+", "-")
                        .replaceAll("^-+|-+$", "");
        if (normalized.isEmpty()) {
            normalized = "landmark";
        }
        if (normalized.length() > MAX_SLUG_LENGTH) {
            normalized = normalized.substring(0, MAX_SLUG_LENGTH).replaceAll("-+$", "");
        }
        return normalized.isEmpty() ? "landmark" : normalized;
    }

    private static String ensureUniqueSlug(String baseSlug, Set<String> usedSlugs) {
        String candidate = baseSlug;
        int suffix = 2;
        while (usedSlugs.contains(candidate)) {
            String suffixStr = "-" + suffix;
            int maxBaseLen = MAX_SLUG_LENGTH - suffixStr.length();
            String trimmedBase =
                    baseSlug.length() > maxBaseLen ? baseSlug.substring(0, maxBaseLen) : baseSlug;
            candidate = trimmedBase + suffixStr;
            suffix++;
        }
        return candidate;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
