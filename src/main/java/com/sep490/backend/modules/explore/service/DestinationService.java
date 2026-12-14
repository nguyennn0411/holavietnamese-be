package com.sep490.backend.modules.explore.service;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.explore.dto.response.DestinationResponse;
import com.sep490.backend.modules.explore.entity.enums.DestinationStatus;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.mapper.DestinationMapper;
import com.sep490.backend.modules.explore.repository.DestinationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Nghiệp vụ điểm đến cho học viên (chỉ bản đã xuất bản).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DestinationService {
    private final DestinationRepository repository;
    private final DestinationLandmarkService landmarkService;

    /** Chi tra du lieu da xuat ban cho nguoi hoc. */
    public List<DestinationResponse> searchPublished(String keyword, VietnamRegion region) {
        return searchPublished(keyword, region, null, null);
    }

    /** Chi tra du lieu da xuat ban cho nguoi hoc, chi loc theo tu khoa va vung mien (bo qua level/topic). */
    public List<DestinationResponse> searchPublished(
            String keyword, VietnamRegion region, String level, String topic) {
        return repository
                .search(keyword, DestinationStatus.PUBLISHED, region, null, null)
                .stream()
                .map(DestinationMapper::toResponse)
                .toList();
    }

    /** Tra chi tiet da xuat ban, bao loi neu noi dung chua duoc cong khai. */
    public DestinationResponse findPublishedById(Long id) {
        return repository
                .findById(id)
                .filter(item -> item.getStatus() == DestinationStatus.PUBLISHED)
                .map(
                        entity ->
                                DestinationMapper.toResponse(
                                        entity, landmarkService.listByDestinationId(entity.getId())))
                .orElseThrow(() -> LearningException.notFound("Destination"));
    }
}
