package com.sep490.backend.modules.explore.controller;

import static org.mockito.Mockito.*;

import com.sep490.backend.modules.explore.dto.request.DestinationExploreContentRequest;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.service.DestinationExploreService;
import com.sep490.backend.modules.explore.service.DestinationService;
import com.sep490.backend.modules.explore.service.LearnerLearningContextService;
import com.sep490.backend.modules.explore.service.RegionalVocabularyService;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử controller Explore phục vụ học viên với dịch vụ giả lập.
 * Loại kiểm thử: Unit Test. Bao gồm tra cứu điểm đến, so sánh từ vùng miền,
 * nội dung công khai/quản trị và các chiều liên kết học tập.
 */
class ExploreControllersTests {
    // Trường hợp: Tìm điểm đến “Hà” miền Bắc và xem chi tiết ID 2.
    // Mong đợi: Gọi đúng phương thức tìm mục đã xuất bản và xem chi tiết.
    @Test
    void destinationControllerDelegatesPublicSearchAndDetail() {
        var service = mock(DestinationService.class);
        var controller = new DestinationController(service);

        controller.search("Hà", VietnamRegion.NORTH, null, null);
        controller.findById(2L);

        verify(service).searchPublished("Hà", VietnamRegion.NORTH, null, null);
        verify(service).findPublishedById(2L);
    }

    // Trường hợp: Liệt kê, phân trang số 2 và xem so sánh từ vùng miền ID 4.
    // Mong đợi: Dịch vụ nhận đúng từ khóa, vùng và kích thước trang công khai.
    @Test
    void regionalControllerDelegatesComparisonQueries() {
        var service = mock(RegionalVocabularyService.class);
        var controller = new RegionalVocabularyController(service);

        controller.list("dứa", VietnamRegion.SOUTH);
        controller.page("dứa", VietnamRegion.SOUTH, 2);
        controller.get(4L);

        verify(service).comparisons("dứa", VietnamRegion.SOUTH);
        verify(service)
                .comparisonPage(
                        "dứa",
                        VietnamRegion.SOUTH,
                        2,
                        RegionalVocabularyService.PUBLIC_PAGE_SIZE);
        verify(service).comparison(4L);
    }

    // Trường hợp: Xem nội dung điểm đến ở chế độ công khai/quản trị rồi lưu liên kết.
    // Mong đợi: Dịch vụ nhận cờ false/true đúng chế độ cùng trang và yêu cầu lưu.
    @Test
    void destinationContentControllerSeparatesPublicAndManagementViews() {
        var service = mock(DestinationExploreService.class);
        var controller = new DestinationExploreController(service);
        var request = new DestinationExploreContentRequest(List.of(1L), List.of("culture"), List.of("scenario"));

        controller.content(3L, 2, null);
        controller.management(3L);
        controller.save(3L, request);

        verify(service).content(3L, false, 2, null);
        verify(service).content(3L, true);
        verify(service).save(3L, request);
    }

    // Trường hợp: Đọc liên kết bài học, điểm đến, văn hóa và từ vựng theo cả hai chiều.
    // Mong đợi: Mỗi endpoint chuyển đúng ID và gọi đúng truy vấn ngữ cảnh học tập.
    @Test
    void learningContextControllerDelegatesBothDirectionsOfEveryLearningLink() {
        var service = mock(LearnerLearningContextService.class);
        var controller = new LearnerLearningContextController(service);

        controller.lesson(1L);
        controller.destination(2L);
        controller.destinationCourses(2L);
        controller.culture("culture-3");
        controller.cultureCourses("culture-3");
        controller.cultureVocabulary("culture-3");
        controller.vocabulary(4L);
        controller.vocabularyCourses(4L);

        verify(service).forLesson(1L);
        verify(service).lessonsForDestination(2L);
        verify(service).coursesForDestination(2L);
        verify(service).lessonsForCulture("culture-3");
        verify(service).coursesForCulture("culture-3");
        verify(service).vocabularyForCulture("culture-3");
        verify(service).lessonsForVocabulary(4L);
        verify(service).coursesForVocabulary(4L);
    }
}
