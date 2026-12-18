package com.sep490.backend.modules.explore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.explore.dto.request.DestinationRequest;
import com.sep490.backend.modules.explore.entity.Destination;
import com.sep490.backend.modules.explore.entity.enums.DestinationStatus;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.repository.DestinationRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * Kiểm thử dịch vụ quản lý điểm đến với repository giả lập.
 * Loại kiểm thử: Unit Test. Bao gồm chuẩn hóa slug, chống trùng,
 * quy trình duyệt và bảo toàn metadata cũ.
 */
class DestinationManagementServiceTests {
    private DestinationRepository repository;
    private DestinationManagementService service;

    @BeforeEach
    void setUp() {
        repository = mock(DestinationRepository.class);
        service =
                new DestinationManagementService(
                        repository,
                        mock(DestinationExploreService.class),
                        mock(DestinationLandmarkService.class));
        when(repository.saveAndFlush(any(Destination.class)))
                .thenAnswer(
                        invocation -> {
                            Destination saved = invocation.getArgument(0);
                            if (saved.getId() == null) saved.setId(100L);
                            return saved;
                        });
    }

    // Trường hợp: Tạo điểm đến có slug viết hoa/khoảng trắng và trường tùy chọn rỗng.
    // Mong đợi: Chuẩn hóa ha-noi, trim nội dung và lưu trạng thái DRAFT.
    @Test
    void createNormalizesSlugTrimsFieldsAndDefaultsToDraft() {
        var response = service.create(request("  HA-NOI  ", null));

        var saved = ArgumentCaptor.forClass(Destination.class);
        verify(repository).saveAndFlush(saved.capture());
        assertThat(response.status()).isEqualTo(DestinationStatus.DRAFT);
        assertThat(saved.getValue().getNameVi()).isEqualTo("Hà Nội");
        assertThat(saved.getValue().getSlug()).isEqualTo("ha-noi");
        assertThat(saved.getValue().getShortDescriptionEn()).isNull();
        assertThat(saved.getValue().getDescriptionVi()).isEqualTo("Thủ đô");
    }

    // Trường hợp: Tạo hoặc sửa điểm đến bằng slug đã có sau chuẩn hóa.
    // Mong đợi: Cả hai thao tác báo CONFLICT.
    @Test
    void createAndUpdateRejectDuplicateSlug() {
        when(repository.existsBySlug("ha-noi")).thenReturn(true);
        assertKind(() -> service.create(request(" HA-NOI ", null)), LearningException.Kind.CONFLICT);

        when(repository.findById(1L)).thenReturn(Optional.of(destination(1L, DestinationStatus.DRAFT)));
        when(repository.existsBySlugExceptId("ha-noi", 1L)).thenReturn(true);
        assertKind(() -> service.update(1L, request("ha-noi", null)), LearningException.Kind.CONFLICT);
    }

    // Trường hợp: Tạo nháp với PUBLISHED, sửa bản PUBLISHED hoặc đặt PUBLISHED khi sửa nháp.
    // Mong đợi: Báo INVALID/CONFLICT, không bỏ qua quy trình duyệt.
    @Test
    void draftEndpointsRejectStatusBypass() {
        assertKind(
                () -> service.createDraft(request("slug", DestinationStatus.PUBLISHED)),
                LearningException.Kind.INVALID);

        when(repository.findById(1L))
                .thenReturn(Optional.of(destination(1L, DestinationStatus.PUBLISHED)));
        assertKind(
                () -> service.updateDraft(1L, request("slug", DestinationStatus.DRAFT)),
                LearningException.Kind.CONFLICT);

        when(repository.findById(2L)).thenReturn(Optional.of(destination(2L, DestinationStatus.DRAFT)));
        assertKind(
                () -> service.updateDraft(2L, request("slug", DestinationStatus.PUBLISHED)),
                LearningException.Kind.INVALID);
    }

    // Trường hợp: Gửi duyệt, phê duyệt và lưu trữ điểm đến theo trạng thái hợp lệ.
    // Mong đợi: Chuyển PENDING_REVIEW, PUBLISHED, ARCHIVED; có thời điểm xuất bản/lưu trữ.
    @Test
    void workflowTransitionsRecordPublicationAndArchiveTimes() {
        when(repository.findById(1L)).thenReturn(Optional.of(destination(1L, DestinationStatus.DRAFT)));
        assertThat(service.submitReview(1L).status()).isEqualTo(DestinationStatus.PENDING_REVIEW);

        when(repository.findById(2L))
                .thenReturn(Optional.of(destination(2L, DestinationStatus.PENDING_REVIEW)));
        var published = service.review(2L, ContentReviewRequest.Decision.APPROVE);
        assertThat(published.status()).isEqualTo(DestinationStatus.PUBLISHED);
        assertThat(published.publishedAt()).isNotNull();

        when(repository.findById(3L))
                .thenReturn(Optional.of(destination(3L, DestinationStatus.PUBLISHED)));
        var archived = service.archive(3L);
        assertThat(archived.status()).isEqualTo(DestinationStatus.ARCHIVED);
        assertThat(archived.archivedAt()).isNotNull();
    }

    // Trường hợp: Từ chối bản chờ duyệt, khôi phục bản lưu trữ và sửa bản xuất bản.
    // Mong đợi: Cả ba kết quả trở về DRAFT.
    @Test
    void rejectRestoreAndReviseReturnContentToDraft() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(destination(1L, DestinationStatus.PENDING_REVIEW)));
        when(repository.findById(2L))
                .thenReturn(Optional.of(destination(2L, DestinationStatus.ARCHIVED)));
        when(repository.findById(3L))
                .thenReturn(Optional.of(destination(3L, DestinationStatus.PUBLISHED)));

        assertThat(service.review(1L, ContentReviewRequest.Decision.REJECT).status())
                .isEqualTo(DestinationStatus.DRAFT);
        assertThat(service.restore(2L).status()).isEqualTo(DestinationStatus.DRAFT);
        assertThat(service.revise(3L).status()).isEqualTo(DestinationStatus.DRAFT);
    }

    // Trường hợp: Lưu trữ mục chờ duyệt, lưu trữ lại mục đã lưu, hoặc thao tác sai với nháp.
    // Mong đợi: Chuyển trạng thái sai báo CONFLICT; lưu trữ lại trả ARCHIVED mà không ghi mới.
    @Test
    void invalidTransitionsAndRepeatedArchiveDoNotWriteUnexpectedly() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(destination(1L, DestinationStatus.PENDING_REVIEW)));
        assertKind(() -> service.archive(1L), LearningException.Kind.CONFLICT);

        var archived = destination(2L, DestinationStatus.ARCHIVED);
        when(repository.findById(2L)).thenReturn(Optional.of(archived));
        assertThat(service.archive(2L).status()).isEqualTo(DestinationStatus.ARCHIVED);
        verify(repository, never()).saveAndFlush(archived);

        when(repository.findById(3L)).thenReturn(Optional.of(destination(3L, DestinationStatus.DRAFT)));
        assertKind(() -> service.restore(3L), LearningException.Kind.CONFLICT);
        assertKind(() -> service.revise(3L), LearningException.Kind.CONFLICT);
        assertKind(
                () -> service.review(3L, ContentReviewRequest.Decision.APPROVE),
                LearningException.Kind.CONFLICT);
    }

    // Trường hợp: Điểm đến không có CEFR/topic được gửi duyệt và phê duyệt.
    // Mong đợi: Hai bước thành công, các trường metadata tiếp tục null.
    @Test
    void workflowAllowsDestinationsWithoutCefrOrTopicOnSubmitAndApprove() {
        var noMetadataDraft = destination(10L, DestinationStatus.DRAFT);
        noMetadataDraft.setRecommendedLevel(null);
        noMetadataDraft.setTopic(null);
        when(repository.findById(10L)).thenReturn(Optional.of(noMetadataDraft));
        var pending = service.submitReview(10L);
        assertThat(pending.status()).isEqualTo(DestinationStatus.PENDING_REVIEW);
        assertThat(pending.recommendedLevel()).isNull();
        assertThat(pending.topic()).isNull();

        var noMetadataPending = destination(11L, DestinationStatus.PENDING_REVIEW);
        noMetadataPending.setRecommendedLevel(null);
        noMetadataPending.setTopic(null);
        when(repository.findById(11L)).thenReturn(Optional.of(noMetadataPending));
        var published = service.review(11L, ContentReviewRequest.Decision.APPROVE);
        assertThat(published.status()).isEqualTo(DestinationStatus.PUBLISHED);
        assertThat(published.recommendedLevel()).isNull();
        assertThat(published.topic()).isNull();
    }

    // Trường hợp: Cập nhật bản nháp cũ khi không truyền CEFR/topic, rồi truyền chuỗi rỗng.
    // Mong đợi: Lần đầu giữ B1/CULTURE; lần sau xóa hai giá trị về null.
    @Test
    void updatePreservesLegacyMetadataWhenOmittedAndClearsOnlyWhenBlank() {
        var existing = destination(20L, DestinationStatus.DRAFT);
        existing.setRecommendedLevel("B1");
        existing.setTopic("CULTURE");
        when(repository.findById(20L)).thenReturn(Optional.of(existing));

        var omittedMetadata = new DestinationRequest(
                "Hà Nội", "Hanoi", "ha-noi-20", VietnamRegion.NORTH,
                null, null, null, null, null, DestinationStatus.DRAFT);
        var preserved = service.updateDraft(20L, omittedMetadata);
        assertThat(preserved.recommendedLevel()).isEqualTo("B1");
        assertThat(preserved.topic()).isEqualTo("CULTURE");

        var explicitClear = new DestinationRequest(
                "Hà Nội", "Hanoi", "ha-noi-20", VietnamRegion.NORTH,
                null, null, null, null, null, "", "", DestinationStatus.DRAFT);
        var cleared = service.updateDraft(20L, explicitClear);
        assertThat(cleared.recommendedLevel()).isNull();
        assertThat(cleared.topic()).isNull();
    }

    private static DestinationRequest request(String slug, DestinationStatus status) {
        return new DestinationRequest(
                " Hà Nội ", " Hanoi ", slug, VietnamRegion.NORTH,
                " Thủ đô Việt Nam ", "   ", " Thủ đô ", null, " ", status);
    }

    private static Destination destination(long id, DestinationStatus status) {
        var destination = new Destination();
        destination.setId(id);
        destination.setNameVi("Hà Nội");
        destination.setNameEn("Hanoi");
        destination.setSlug("ha-noi-" + id);
        destination.setRegion(VietnamRegion.NORTH);
        destination.setRecommendedLevel("A1");
        destination.setTopic("CULTURE");
        destination.setStatus(status);
        return destination;
    }

    private static void assertKind(Runnable action, LearningException.Kind expected) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(expected));
    }
}
