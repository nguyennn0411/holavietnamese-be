package com.sep490.backend.modules.vocabulary.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.modules.vocabulary.controller.management.VocabularyManagementController;
import com.sep490.backend.modules.vocabulary.dto.request.VocabularyMeaningRequest;
import com.sep490.backend.modules.vocabulary.dto.request.VocabularyRequest;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.service.VocabularyManagementService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử controller quản trị từ vựng với dịch vụ giả lập.
 * Loại kiểm thử: Unit Test. Bao gồm chuyển tham số tra cứu,
 * lệnh tạo/sửa/duyệt và thông điệp cho thao tác hàng loạt.
 */
class VocabularyManagementControllerTests {
    private VocabularyManagementService service;
    private VocabularyManagementController controller;

    @BeforeEach
    void setUp() {
        service = mock(VocabularyManagementService.class);
        controller = new VocabularyManagementController(service);
    }

    // Trường hợp: Gọi ba endpoint phân trang, tìm kiếm và xem chi tiết từ vựng.
    // Mong đợi: Controller chuyển đúng bộ lọc, số trang, kích thước và ID cho dịch vụ.
    @Test
    void readEndpointsForwardEveryFilterAndIdentifier() {
        controller.page("xin", VocabularyStatus.DRAFT, "noun", null, null, 2, 15);
        controller.search("chào", VocabularyStatus.PUBLISHED, "phrase");
        controller.findById(9L);

        verify(service).searchPage("xin", VocabularyStatus.DRAFT, "noun", null, null, 2, 15, false);
        verify(service).search("chào", VocabularyStatus.PUBLISHED, "phrase");
        verify(service).findById(9L);
    }

    // Trường hợp: Tạo, sửa, gửi duyệt, lưu trữ, khôi phục và chỉnh sửa lại từ ID 7.
    // Mong đợi: Mỗi lệnh gọi đúng phương thức dịch vụ và trả thông điệp tương ứng.
    @Test
    void writeAndWorkflowEndpointsDelegateToMatchingServiceMethods() {
        var request = new VocabularyRequest(
                "xin", null, "noun", null, VocabularyStatus.DRAFT,
                List.of(new VocabularyMeaningRequest("hello", null, null, 0, List.of())));

        assertThat(controller.create(request).getMessage()).contains("created");
        assertThat(controller.update(7L, request).getMessage()).contains("updated");
        assertThat(controller.submitReview(7L).getMessage()).contains("submitted");
        controller.archive(7L);
        controller.restore(7L);
        assertThat(controller.revise(7L).getMessage()).contains("draft");

        verify(service).createDraft(request);
        verify(service).updateDraft(7L, request);
        verify(service).submitReview(7L);
        verify(service).archive(7L);
        verify(service).restore(7L);
        verify(service).revise(7L);
    }

    // Trường hợp: Gửi duyệt hàng loạt khi có 0 rồi 3 bản nháp hợp lệ.
    // Mong đợi: Thông điệp phân biệt không có mục và có 3 mục; dịch vụ được gọi hai lần.
    @Test
    void bulkSubmissionReturnsCountSpecificMessages() {
        when(service.submitAllDrafts()).thenReturn(0, 3);

        var none = controller.submitAllDrafts();
        var three = controller.submitAllDrafts();

        assertThat(none.getMessage()).contains("No valid draft");
        assertThat(three.getMessage()).contains("3 vocabulary");
        verify(service, times(2)).submitAllDrafts();
    }

    // Trường hợp: Phê duyệt ID 3, từ chối ID 4 và phê duyệt hàng loạt 0 rồi 2 mục.
    // Mong đợi: Chuyển đúng quyết định cho dịch vụ và trả thông điệp theo từng kết quả.
    @Test
    void reviewAndBulkApprovalReturnDecisionSpecificMessages() {
        var approved = controller.review(
                3L, new ContentReviewRequest(ContentReviewRequest.Decision.APPROVE));
        var rejected = controller.review(
                4L, new ContentReviewRequest(ContentReviewRequest.Decision.REJECT));
        when(service.approveAllPending()).thenReturn(0, 2);

        var none = controller.approveAllPending();
        var two = controller.approveAllPending();

        assertThat(approved.getMessage()).contains("approved");
        assertThat(rejected.getMessage()).contains("draft");
        assertThat(none.getMessage()).contains("No vocabulary");
        assertThat(two.getMessage()).contains("2 vocabulary");
        verify(service).review(3L, ContentReviewRequest.Decision.APPROVE);
        verify(service).review(4L, ContentReviewRequest.Decision.REJECT);
    }
}
