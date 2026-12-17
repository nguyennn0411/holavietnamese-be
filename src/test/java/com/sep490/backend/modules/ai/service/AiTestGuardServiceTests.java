package com.sep490.backend.modules.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử chặn trợ lý AI hỗ trợ làm bài kiểm tra đang mở.
 * Loại kiểm thử: Unit Test với ContentStore giả lập.
 * Bao gồm phát hiện bài đang làm, câu hỏi chép lại và phần prompt chống gian lận.
 */
class AiTestGuardServiceTests {
    private ContentStore db;
    private AiTestGuardService guard;

    private final List<AiTestGuardService.ViewedQuestion> viewed = List.of(
            new AiTestGuardService.ViewedQuestion(
                    "How do you say 'thank you very much' politely to an older person?",
                    "Cách nói 'cảm ơn rất nhiều' lịch sự với người lớn tuổi là gì?",
                    List.of("Cảm ơn bác nhiều ạ", "Cảm ơn mày nhé", "Không có gì", "Xin lỗi")),
            new AiTestGuardService.ViewedQuestion(
                    "Which word means 'market'?",
                    "Từ nào có nghĩa là 'chợ'?",
                    List.of("chợ", "trường", "nhà ga", "bệnh viện")));

    @BeforeEach
    void setUp() {
        db = mock(ContentStore.class);
        guard = new AiTestGuardService(db);
    }

    // Trường hợp: Học viên ID 5 có một lượt quiz đang mở.
    // Mong đợi: Chặn dùng AI với mã AI_BLOCKED_DURING_TEST.
    @Test
    void blocksAiWhileQuizAttemptIsOpen() {
        when(db.count(contains("FROM quiz_attempts"), eq(5L))).thenReturn(1L);

        assertThatThrownBy(() -> guard.assertNotInActiveTest(5L))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.AI_BLOCKED_DURING_TEST);
    }

    // Trường hợp: Học viên ID 5 có một bài đánh giá Learning Path đang mở.
    // Mong đợi: Trạng thái active test là true.
    @Test
    void blocksAiWhilePathAssessmentIsOpen() {
        when(db.count(contains("FROM learning_path_assessments"), eq(5L))).thenReturn(1L);

        assertThat(guard.isInActiveTest(5L)).isTrue();
    }

    // Trường hợp: Học viên không có quiz hoặc đánh giá đang mở.
    // Mong đợi: Trạng thái active test là false.
    @Test
    void allowsAiWithoutOpenTests() {
        assertThat(guard.isInActiveTest(5L)).isFalse();
    }

    // Trường hợp: Chép câu hỏi về cách cảm ơn bằng tiếng Việt không dấu hoặc tiếng Anh.
    // Mong đợi: Khớp với câu hỏi kiểm tra đã xem.
    @Test
    void matchesPastedQuestionEvenWithoutAccents() {
        assertThat(guard.matchViewedTestQuestion(
                "cho minh hoi: cach noi cam on rat nhieu lich su voi nguoi lon tuoi la gi?", viewed)).isPresent();
        assertThat(guard.matchViewedTestQuestion(
                "How do you say thank you very much politely to an older person", viewed)).isPresent();
    }

    // Trường hợp: Diễn đạt lại từ trí nhớ câu hỏi về lời cảm ơn lịch sự.
    // Mong đợi: Vẫn phát hiện câu hỏi đã xem.
    @Test
    void matchesQuestionRetypedFromMemory() {
        assertThat(guard.matchViewedTestQuestion(
                "nói cảm ơn rất nhiều với người lớn tuổi sao cho lịch sự", viewed)).isPresent();
    }

    // Trường hợp: Học viên đưa các lựa chọn chợ/trường/nhà ga hoặc một đáp án lịch sự.
    // Mong đợi: Nhận ra nội dung trùng câu hỏi/đáp án của bài kiểm tra đã xem.
    @Test
    void matchesWhenLearnerListsTheChoices() {
        assertThat(guard.matchViewedTestQuestion("chợ hay trường hay nhà ga?", viewed)).isPresent();
        assertThat(guard.matchViewedTestQuestion("đáp án là Cảm ơn bác nhiều ạ đúng không", viewed)).isPresent();
    }

    // Trường hợp: Hỏi kiến thức chung về thanh điệu, chợ và cảm ơn.
    // Mong đợi: Không gắn nhầm với câu hỏi kiểm tra cụ thể.
    @Test
    void allowsGeneralLessonQuestions() {
        assertThat(guard.matchViewedTestQuestion("Thanh điệu trong tiếng Việt có mấy loại?", viewed)).isEmpty();
        assertThat(guard.matchViewedTestQuestion("chợ là gì", viewed)).isEmpty();
        assertThat(guard.matchViewedTestQuestion("What does cảm ơn mean?", viewed)).isEmpty();
    }

    // Trường hợp: Tạo phần prompt chống gian lận khi chưa có hoặc đã có câu hỏi đã xem.
    // Mong đợi: Danh sách rỗng không tạo phần prompt; danh sách có dữ liệu nêu câu hỏi/lựa chọn.
    @Test
    void promptSectionListsViewedQuestionsOnlyWhenThereAreSome() {
        assertThat(guard.buildAntiCheatPromptSection(List.of())).isEmpty();
        String section = guard.buildAntiCheatPromptSection(viewed);
        assertThat(section).contains("CHỐNG GIAN LẬN").contains("Từ nào có nghĩa là 'chợ'?").contains("nhà ga");
    }
}
