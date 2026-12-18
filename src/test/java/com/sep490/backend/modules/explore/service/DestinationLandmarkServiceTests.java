package com.sep490.backend.modules.explore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.explore.dto.request.DestinationLandmarkRequest;
import com.sep490.backend.modules.explore.entity.DestinationLandmark;
import com.sep490.backend.modules.explore.repository.DestinationLandmarkRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

/**
 * Kiểm thử dịch vụ quản lý địa danh thuộc điểm đến.
 * Loại kiểm thử: Unit Test với repository giả lập.
 * Bao gồm URL ảnh an toàn, đồng bộ danh sách, ID ổn định và slug duy nhất.
 */
class DestinationLandmarkServiceTests {

    private DestinationLandmarkRepository repository;
    private DestinationLandmarkService service;

    @BeforeEach
    void setUp() {
        repository = mock(DestinationLandmarkRepository.class);
        service = new DestinationLandmarkService(repository);
    }

    // Trường hợp: URL ảnh null, rỗng, HTTP hoặc HTTPS hợp lệ.
    // Mong đợi: Bộ kiểm tra chấp nhận, không ném ngoại lệ.
    @Test
    void validateImageUrlAllowsHttpHttpsAndBlank() {
        assertThatCode(() -> DestinationLandmarkService.validateImageUrl(null))
                .doesNotThrowAnyException();
        assertThatCode(() -> DestinationLandmarkService.validateImageUrl("   "))
                .doesNotThrowAnyException();
        assertThatCode(
                        () ->
                                DestinationLandmarkService.validateImageUrl(
                                        "https://upload.wikimedia.org/wikipedia/commons/test.jpg"))
                .doesNotThrowAnyException();
        assertThatCode(
                        () ->
                                DestinationLandmarkService.validateImageUrl(
                                        "http://example.com/image.png"))
                .doesNotThrowAnyException();
    }

    // Trường hợp: URL dùng javascript/data/file/blob/ftp, có thông tin đăng nhập,
    // sai cú pháp hoặc quá dài khoảng 2.040 ký tự đường dẫn.
    // Mong đợi: Mỗi URL đều bị từ chối bằng LearningException.
    @Test
    void validateImageUrlRejectsUnsafeSchemesUserinfoAndOversizedUrls() {
        for (String bad :
                List.of(
                        "javascript:alert(1)",
                        "data:image/png;base64,AAAA",
                        "file:///etc/passwd",
                        "blob:https://example.com/123",
                        "ftp://example.com/img.jpg",
                        "https://user:pass@example.com/img.jpg",
                        "not a valid url",
                        "https://example.com/" + "a".repeat(2040))) {
            assertThatThrownBy(() -> DestinationLandmarkService.validateImageUrl(bad))
                    .as("Expected rejection for URL: %s", bad)
                    .isInstanceOf(LearningException.class);
        }
    }

    // Trường hợp: Đồng bộ địa danh với danh sách yêu cầu null.
    // Mong đợi: Trả địa danh cũ ID 10 và không xóa hoặc lưu lại.
    @Test
    void syncLandmarksNullLeavesExistingUntouched() {
        var existing = landmark(10L, 1L, "ho-hoan-kiem", "Hồ Hoàn Kiếm", "Hoan Kiem Lake", 1);
        when(repository.findByDestinationIdOrderByDisplayOrderAscIdAsc(1L))
                .thenReturn(List.of(existing));

        var result = service.syncLandmarks(1L, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(10L);
        verify(repository, never()).deleteAll(anyList());
        verify(repository, never()).saveAllAndFlush(anyList());
    }

    // Trường hợp: Đồng bộ địa danh với danh sách rỗng.
    // Mong đợi: Xóa địa danh cũ, flush và trả danh sách rỗng.
    @Test
    void syncLandmarksEmptyListRemovesAllExisting() {
        var existing = landmark(10L, 1L, "ho-hoan-kiem", "Hồ Hoàn Kiếm", "Hoan Kiem Lake", 1);
        when(repository.findByDestinationIdOrderByDisplayOrderAscIdAsc(1L))
                .thenReturn(List.of(existing))
                .thenReturn(List.of());

        var result = service.syncLandmarks(1L, List.of());

        assertThat(result).isEmpty();
        verify(repository).deleteAll(List.of(existing));
        verify(repository).flush();
    }

    // Trường hợp: Yêu cầu đồng bộ cho điểm đến ID 1 lại chứa địa danh ID 999 của nơi khác.
    // Mong đợi: Ném LearningException có ID 999 và không lưu danh sách mới.
    @Test
    void syncLandmarksRejectsCrossDestinationId() {
        var existing = landmark(10L, 1L, "ho-hoan-kiem", "Hồ Hoàn Kiếm", "Hoan Kiem Lake", 1);
        when(repository.findByDestinationIdOrderByDisplayOrderAscIdAsc(1L))
                .thenReturn(List.of(existing));

        var foreignRequest =
                new DestinationLandmarkRequest(
                        999L,
                        null,
                        "Cầu Rồng",
                        "Dragon Bridge",
                        null,
                        null,
                        "https://example.com/dragon.jpg",
                        null,
                        1);

        assertThatThrownBy(() -> service.syncLandmarks(1L, List.of(foreignRequest)))
                .isInstanceOf(LearningException.class)
                .hasMessageContaining("999");
        verify(repository, never()).saveAllAndFlush(anyList());
    }

    // Trường hợp: Thêm hai địa danh tên tiếng Anh gần trùng và sửa địa danh ID 10.
    // Mong đợi: Giữ ID/slug cũ khi sửa, tạo hai slug riêng và lưu thứ tự 1, 2, 3.
    @Test
    @SuppressWarnings("unchecked")
    void syncLandmarksPreservesOrderStableIdsAndGeneratesUniqueSlugs() {
        var existing = landmark(10L, 1L, "ho-hoan-kiem", "Hồ Hoàn Kiếm", "Hoan Kiem Lake", 1);
        when(repository.findByDestinationIdOrderByDisplayOrderAscIdAsc(1L))
                .thenReturn(List.of(existing));

        var req1 =
                new DestinationLandmarkRequest(
                        null,
                        null,
                        "Văn Miếu",
                        "Temple of Literature",
                        "Mô tả",
                        "Description",
                        "https://example.com/temple.jpg",
                        "CC BY-SA 4.0",
                        1);
        var req2 =
                new DestinationLandmarkRequest(
                        10L,
                        null,
                        "Hồ Hoàn Kiếm",
                        "Hoan Kiem Lake",
                        "Mô tả mới",
                        "Updated desc",
                        "https://example.com/lake.jpg",
                        null,
                        2);
        var req3 =
                new DestinationLandmarkRequest(
                        null,
                        null,
                        "Văn Miếu 2",
                        "Temple of Literature",
                        null,
                        null,
                        null,
                        null,
                        3);

        service.syncLandmarks(1L, List.of(req1, req2, req3));

        ArgumentCaptor<List<DestinationLandmark>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAllAndFlush(captor.capture());
        List<DestinationLandmark> saved = captor.getValue();
        assertThat(saved).hasSize(3);
        assertThat(saved.get(0).getSlug()).isEqualTo("temple-of-literature");
        assertThat(saved.get(0).getDisplayOrder()).isEqualTo(1);
        assertThat(saved.get(1).getId()).isEqualTo(10L);
        assertThat(saved.get(1).getSlug()).isEqualTo("ho-hoan-kiem");
        assertThat(saved.get(1).getDisplayOrder()).isEqualTo(2);
        assertThat(saved.get(2).getSlug()).isEqualTo("temple-of-literature-2");
        assertThat(saved.get(2).getDisplayOrder()).isEqualTo(3);
    }

    private static DestinationLandmark landmark(
            Long id, Long destinationId, String slug, String nameVi, String nameEn, int order) {
        DestinationLandmark entity = new DestinationLandmark();
        entity.setId(id);
        entity.setDestinationId(destinationId);
        entity.setSlug(slug);
        entity.setNameVi(nameVi);
        entity.setNameEn(nameEn);
        entity.setDisplayOrder(order);
        return entity;
    }
}
