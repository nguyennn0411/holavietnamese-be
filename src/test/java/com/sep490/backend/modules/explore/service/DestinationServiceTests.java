package com.sep490.backend.modules.explore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.explore.entity.Destination;
import com.sep490.backend.modules.explore.entity.enums.DestinationStatus;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.repository.DestinationRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử dịch vụ tra cứu điểm đến công khai.
 * Loại kiểm thử: Unit Test với repository giả lập.
 * Bao gồm lọc trạng thái xuất bản và ẩn điểm đến nháp/không tồn tại.
 */
class DestinationServiceTests {
    private DestinationRepository repository;
    private DestinationService service;

    @BeforeEach
    void setUp() {
        repository = mock(DestinationRepository.class);
        service = new DestinationService(repository, mock(DestinationLandmarkService.class));
    }

    // Trường hợp: Tìm điểm đến “Hà” miền Bắc, có hoặc không truyền thêm A1/FOOD.
    // Mong đợi: Cả hai truy vấn chỉ yêu cầu PUBLISHED và bỏ qua level/topic cũ.
    @Test
    void searchAlwaysAddsPublishedStatusFilterAndIgnoresLevelAndTopic() {
        when(repository.search("Hà", DestinationStatus.PUBLISHED, VietnamRegion.NORTH, null, null))
                .thenReturn(List.of(destination(1L, DestinationStatus.PUBLISHED)));

        assertThat(service.searchPublished("Hà", VietnamRegion.NORTH)).hasSize(1);
        assertThat(service.searchPublished("Hà", VietnamRegion.NORTH, "A1", "FOOD")).hasSize(1);
        verify(repository, org.mockito.Mockito.times(2))
                .search("Hà", DestinationStatus.PUBLISHED, VietnamRegion.NORTH, null, null);
    }

    // Trường hợp: Xem chi tiết điểm đến PUBLISHED, DRAFT và ID không tồn tại.
    // Mong đợi: Chỉ ID 1 trả dữ liệu; ID 2 và 3 đều báo NOT_FOUND.
    @Test
    void detailReturnsPublishedDestinationAndHidesDraftOrMissingRows() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(destination(1L, DestinationStatus.PUBLISHED)));
        when(repository.findById(2L))
                .thenReturn(Optional.of(destination(2L, DestinationStatus.DRAFT)));
        when(repository.findById(3L)).thenReturn(Optional.empty());

        assertThat(service.findPublishedById(1L).id()).isEqualTo(1L);
        for (long hiddenId : List.of(2L, 3L)) {
            assertThatThrownBy(() -> service.findPublishedById(hiddenId))
                    .isInstanceOfSatisfying(
                            LearningException.class,
                            error -> assertThat(error.kind()).isEqualTo(LearningException.Kind.NOT_FOUND));
        }
    }

    private static Destination destination(long id, DestinationStatus status) {
        var destination = new Destination();
        destination.setId(id);
        destination.setNameVi("Hà Nội");
        destination.setNameEn("Hanoi");
        destination.setSlug("ha-noi-" + id);
        destination.setRegion(VietnamRegion.NORTH);
        destination.setStatus(status);
        return destination;
    }
}
