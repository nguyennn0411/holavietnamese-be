package com.sep490.backend.modules.explore.repository;

import com.sep490.backend.modules.explore.entity.DestinationLandmark;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Truy vấn địa danh.
 */
public interface DestinationLandmarkRepository extends JpaRepository<DestinationLandmark, Long> {

    List<DestinationLandmark> findByDestinationIdOrderByDisplayOrderAscIdAsc(Long destinationId);

    boolean existsByDestinationId(Long destinationId);
}
