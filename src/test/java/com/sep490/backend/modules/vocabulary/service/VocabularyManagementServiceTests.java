package com.sep490.backend.modules.vocabulary.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.vocabulary.dto.request.VocabularyExampleRequest;
import com.sep490.backend.modules.vocabulary.dto.request.VocabularyMeaningRequest;
import com.sep490.backend.modules.vocabulary.dto.request.VocabularyRequest;
import com.sep490.backend.modules.vocabulary.entity.VocabularyWord;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.repository.VocabularyRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Kiểm thử quản lý từ vựng của người biên soạn bằng repository mock.
 * Loại kiểm thử: Unit Test. Bao gồm chuẩn hóa dữ liệu, kiểm tra trùng,
 * chuyển trạng thái duyệt, thao tác hàng loạt và tra cứu.
 */
class VocabularyManagementServiceTests {
    private VocabularyRepository repository;
    private JdbcTemplate jdbc;
    private VocabularyManagementService service;

    @BeforeEach
    void setUp() {
        repository = mock(VocabularyRepository.class);
        jdbc = mock(JdbcTemplate.class);
        service = new VocabularyManagementService(repository, jdbc);

        // Return the same entity to emulate saveAndFlush without starting Spring/JPA.
        when(repository.saveAndFlush(any(VocabularyWord.class)))
                .thenAnswer(
                        invocation -> {
                            VocabularyWord saved = invocation.getArgument(0);
                            if (saved.getId() == null) saved.setId(100L);
                            return saved;
                        });
    }

    // Trường hợp: Tạo từ có khoảng trắng thừa, trường rỗng, nghĩa và ví dụ lồng nhau.
    // Mong đợi: Lưu bản nháp, chuẩn hóa "Xin chào", khóa "xin chao", audio và nghĩa/ví dụ; trường trống thành null.
    @Test
    void createNormalizesFieldsMapsNestedContentAndDefaultsToDraft() {
        var request =
                new VocabularyRequest(
                        "  Xin   chào  ",
                        "   ",
                        " phrase ",
                        " /audio.mp3 ",
                        null,
                        List.of(
                                new VocabularyMeaningRequest(
                                        " hello ",
                                        " greeting ",
                                        "   ",
                                        null,
                                        List.of(
                                                new VocabularyExampleRequest(
                                                        " Xin chào! ", " Hello! ", " ", null)),
                                        " lời chào ",
                                        List.of("formal"))));

        var response = service.create(request);

        var saved = ArgumentCaptor.forClass(VocabularyWord.class);
        verify(repository).saveAndFlush(saved.capture());
        assertThat(response.status()).isEqualTo(VocabularyStatus.DRAFT);
        assertThat(saved.getValue().getWord()).isEqualTo("Xin chào");
        assertThat(saved.getValue().getSearchWord()).isEqualTo("xin chao");
        assertThat(saved.getValue().getPronunciation()).isNull();
        assertThat(saved.getValue().getAudioUrl()).isEqualTo("/audio.mp3");
        assertThat(saved.getValue().getMeanings()).singleElement()
                .satisfies(
                        meaning -> {
                            assertThat(meaning.getTranslationEn()).isEqualTo("hello");
                            assertThat(meaning.getUsageNote()).isNull();
                            assertThat(meaning.getExamples()).singleElement()
                                    .satisfies(example -> assertThat(example.getExampleVi()).isEqualTo("Xin chào!"));
                        });
    }

    // Trường hợp: Tạo trùng từ "Thơm" cùng loại từ và tạo "Thom" khác dấu.
    // Mong đợi: Từ trùng báo CONFLICT, không lưu; từ khác dấu vẫn được tạo.
    @Test
    void createRejectsAccentSensitiveDuplicateButAllowsDifferentVietnameseWord() {
        var existing = word(9L, "Thơm", VocabularyStatus.DRAFT);
        when(repository.findByWordIgnoreCaseAndPartOfSpeechIgnoreCase("Thơm", "noun"))
                .thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.create(request(" Thơm ", VocabularyStatus.DRAFT)))
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(LearningException.Kind.CONFLICT));
        verify(repository, never()).saveAndFlush(any(VocabularyWord.class));

        // The explicit normalized comparison protects Vietnamese words that differ by accents.
        when(repository.findByWordIgnoreCaseAndPartOfSpeechIgnoreCase("Thom", "noun"))
                .thenReturn(List.of(existing));
        assertThat(service.create(request("Thom", VocabularyStatus.DRAFT)).word()).isEqualTo("Thom");
    }

    // Trường hợp: Cố tạo bản nháp với trạng thái PUBLISHED, sửa từ đã xuất bản hoặc nâng trạng thái khi sửa nháp.
    // Mong đợi: Báo INVALID, CONFLICT, INVALID tương ứng.
    @Test
    void createDraftAndUpdateDraftRejectStatusBypass() {
        assertKind(
                () -> service.createDraft(request("word", VocabularyStatus.PUBLISHED)),
                LearningException.Kind.INVALID);

        when(repository.findById(1L)).thenReturn(Optional.of(word(1L, "word", VocabularyStatus.PUBLISHED)));
        assertKind(
                () -> service.updateDraft(1L, request("word", VocabularyStatus.DRAFT)),
                LearningException.Kind.CONFLICT);

        when(repository.findById(2L)).thenReturn(Optional.of(word(2L, "word", VocabularyStatus.DRAFT)));
        assertKind(
                () -> service.updateDraft(2L, request("word", VocabularyStatus.PUBLISHED)),
                LearningException.Kind.INVALID);
    }

    // Trường hợp: Gửi nháp duyệt, khôi phục từ lưu trữ, sửa từ đã xuất bản và gọi hai thao tác sau trên bản nháp.
    // Mong đợi: Chuyển sang PENDING_REVIEW, DRAFT, DRAFT; hai thao tác sai trạng thái báo CONFLICT.
    @Test
    void submitRestoreAndReviseEnforceTheirSourceStates() {
        when(repository.findById(1L)).thenReturn(Optional.of(word(1L, "word", VocabularyStatus.DRAFT)));
        assertThat(service.submitReview(1L).status()).isEqualTo(VocabularyStatus.PENDING_REVIEW);

        when(repository.findById(2L)).thenReturn(Optional.of(word(2L, "word", VocabularyStatus.ARCHIVED)));
        assertThat(service.restore(2L).status()).isEqualTo(VocabularyStatus.DRAFT);

        when(repository.findById(3L)).thenReturn(Optional.of(word(3L, "word", VocabularyStatus.PUBLISHED)));
        assertThat(service.revise(3L).status()).isEqualTo(VocabularyStatus.DRAFT);

        when(repository.findById(4L)).thenReturn(Optional.of(word(4L, "word", VocabularyStatus.DRAFT)));
        assertKind(() -> service.restore(4L), LearningException.Kind.CONFLICT);
        assertKind(() -> service.revise(4L), LearningException.Kind.CONFLICT);
    }

    // Trường hợp: Lưu trữ từ đang chờ duyệt và gọi lại với từ đã lưu trữ.
    // Mong đợi: Trường hợp đầu báo CONFLICT; trường hợp sau giữ ARCHIVED và không ghi database lần nữa.
    @Test
    void archiveRejectsPendingAndIsIdempotentForArchivedWord() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(word(1L, "word", VocabularyStatus.PENDING_REVIEW)));
        assertKind(() -> service.archive(1L), LearningException.Kind.CONFLICT);

        var archived = word(2L, "word", VocabularyStatus.ARCHIVED);
        when(repository.findById(2L)).thenReturn(Optional.of(archived));
        assertThat(service.archive(2L).status()).isEqualTo(VocabularyStatus.ARCHIVED);

        // No second database write is needed for an already archived word.
        verify(repository, never()).saveAndFlush(archived);
    }

    // Trường hợp: Duyệt và từ chối hai từ PENDING_REVIEW; thử duyệt từ DRAFT.
    // Mong đợi: Chuyển sang PUBLISHED, DRAFT; thao tác cuối báo CONFLICT.
    @Test
    void reviewApprovesOrRejectsOnlyPendingWords() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(word(1L, "approve", VocabularyStatus.PENDING_REVIEW)));
        when(repository.findById(2L))
                .thenReturn(Optional.of(word(2L, "reject", VocabularyStatus.PENDING_REVIEW)));
        when(repository.findById(3L))
                .thenReturn(Optional.of(word(3L, "draft", VocabularyStatus.DRAFT)));

        assertThat(service.review(1L, ContentReviewRequest.Decision.APPROVE).status())
                .isEqualTo(VocabularyStatus.PUBLISHED);
        assertThat(service.review(2L, ContentReviewRequest.Decision.REJECT).status())
                .isEqualTo(VocabularyStatus.DRAFT);
        assertKind(
                () -> service.review(3L, ContentReviewRequest.Decision.APPROVE),
                LearningException.Kind.CONFLICT);
    }

    // Trường hợp: Gửi toàn bộ bản nháp sang trạng thái chờ duyệt.
    // Mong đợi: Trả số lượng 4 và gọi repository với DRAFT, PENDING_REVIEW cùng thời điểm cập nhật.
    @Test
    void bulkSubmissionDelegatesDraftToPendingTransition() {
        when(repository.submitAllDrafts(
                        org.mockito.ArgumentMatchers.eq(VocabularyStatus.DRAFT),
                        org.mockito.ArgumentMatchers.eq(VocabularyStatus.PENDING_REVIEW),
                        any(java.time.Instant.class)))
                .thenReturn(4);

        assertThat(service.submitAllDrafts()).isEqualTo(4);
        verify(repository).submitAllDrafts(
                org.mockito.ArgumentMatchers.eq(VocabularyStatus.DRAFT),
                org.mockito.ArgumentMatchers.eq(VocabularyStatus.PENDING_REVIEW),
                any(java.time.Instant.class));
    }

    // Trường hợp: Tìm với từ khóa dài 201 ký tự, tìm trang theo bộ lọc và tra cứu từ theo ID.
    // Mong đợi: Từ khóa dài báo INVALID; kết quả tìm có 1 từ và hai thao tác tra cứu trả đúng từ ID 5.
    @Test
    void searchPageValidatesKeywordAndReferenceLookupsDelegateToRepository() {
        assertKind(
                () -> service.searchPage("x".repeat(201), null, null, 0, 20, false),
                LearningException.Kind.INVALID);

        when(repository.searchPage("xin", VocabularyStatus.DRAFT, "noun", -1, 500, true, true))
                .thenReturn(new PageImpl<>(List.of(word(1L, "xin", VocabularyStatus.DRAFT))));
        assertThat(service.searchPage("xin", VocabularyStatus.DRAFT, "noun", -1, 500, true))
                .hasSize(1);

        var row = word(5L, "five", VocabularyStatus.DRAFT);
        when(repository.findById(5L)).thenReturn(Optional.of(row));
        when(repository.findAllById(List.of(5L))).thenReturn(List.of(row));
        assertThat(service.findExistingWord(5L)).contains(row);
        assertThat(service.findExistingWords(List.of(5L))).containsExactly(row);
    }

    private static VocabularyRequest request(String text, VocabularyStatus status) {
        return new VocabularyRequest(
                text,
                null,
                "noun",
                "A1",
                "CULTURE",
                null,
                status,
                List.of(new VocabularyMeaningRequest("meaning", null, null, 0, List.of())));
    }

    private static VocabularyWord word(long id, String text, VocabularyStatus status) {
        var word = new VocabularyWord();
        word.setId(id);
        word.setWord(text);
        word.setPartOfSpeech("noun");
        word.setCefrLevel("A1");
        word.setTopic("CULTURE");
        word.setStatus(status);
        return word;
    }

    private static void assertKind(Runnable action, LearningException.Kind expected) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(expected));
    }
}
