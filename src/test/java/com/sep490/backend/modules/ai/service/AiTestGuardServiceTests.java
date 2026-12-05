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

    @Test
    void blocksAiWhileQuizAttemptIsOpen() {
        when(db.count(contains("FROM quiz_attempts"), eq(5L))).thenReturn(1L);

        assertThatThrownBy(() -> guard.assertNotInActiveTest(5L))
                .isInstanceOf(AppException.class)
                .extracting(e -> ((AppException) e).getErrorCode())
                .isEqualTo(ErrorCode.AI_BLOCKED_DURING_TEST);
    }

    @Test
    void blocksAiWhilePathAssessmentIsOpen() {
        when(db.count(contains("FROM learning_path_assessments"), eq(5L))).thenReturn(1L);

        assertThat(guard.isInActiveTest(5L)).isTrue();
    }

    @Test
    void allowsAiWithoutOpenTests() {
        assertThat(guard.isInActiveTest(5L)).isFalse();
    }

    @Test
    void matchesPastedQuestionEvenWithoutAccents() {
        assertThat(guard.matchViewedTestQuestion(
                "cho minh hoi: cach noi cam on rat nhieu lich su voi nguoi lon tuoi la gi?", viewed)).isPresent();
        assertThat(guard.matchViewedTestQuestion(
                "How do you say thank you very much politely to an older person", viewed)).isPresent();
    }

    @Test
    void matchesQuestionRetypedFromMemory() {
        assertThat(guard.matchViewedTestQuestion(
                "nói cảm ơn rất nhiều với người lớn tuổi sao cho lịch sự", viewed)).isPresent();
    }

    @Test
    void matchesWhenLearnerListsTheChoices() {
        assertThat(guard.matchViewedTestQuestion("chợ hay trường hay nhà ga?", viewed)).isPresent();
        assertThat(guard.matchViewedTestQuestion("đáp án là Cảm ơn bác nhiều ạ đúng không", viewed)).isPresent();
    }

    @Test
    void allowsGeneralLessonQuestions() {
        assertThat(guard.matchViewedTestQuestion("Thanh điệu trong tiếng Việt có mấy loại?", viewed)).isEmpty();
        assertThat(guard.matchViewedTestQuestion("chợ là gì", viewed)).isEmpty();
        assertThat(guard.matchViewedTestQuestion("What does cảm ơn mean?", viewed)).isEmpty();
    }

    @Test
    void promptSectionListsViewedQuestionsOnlyWhenThereAreSome() {
        assertThat(guard.buildAntiCheatPromptSection(List.of())).isEmpty();
        String section = guard.buildAntiCheatPromptSection(viewed);
        assertThat(section).contains("CHỐNG GIAN LẬN").contains("Từ nào có nghĩa là 'chợ'?").contains("nhà ga");
    }
}
