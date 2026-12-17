package com.sep490.backend.modules.vocabulary.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.vocabulary.dto.response.DictionaryMetadata;
import com.sep490.backend.modules.vocabulary.entity.VocabularyWord;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.repository.VocabularyRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;

/**
 * Kiểm thử tra cứu từ điển dành cho học viên qua repository mock.
 * Loại kiểm thử: Unit Test. Bao gồm tìm kiếm từ công khai, phân trang và liên kết từ liên quan.
 */
class VocabularyServiceTests {
    private VocabularyRepository repository;
    private VocabularyService service;

    @BeforeEach
    void setUp() {
        repository = mock(VocabularyRepository.class);
        service = new VocabularyService(repository);
    }

    // Trường hợp: Tìm kiếm và xem chi tiết từ PUBLISHED, rồi truy cập từ DRAFT.
    // Mong đợi: Chỉ trả từ đã xuất bản; bản nháp báo NOT_FOUND.
    @Test
    void searchAndDetailNeverExposeUnpublishedWords() {
        var published = word(1L, "xin chào", "phrase", VocabularyStatus.PUBLISHED);
        when(repository.search("xin", VocabularyStatus.PUBLISHED, "phrase", false))
                .thenReturn(List.of(published));
        when(repository.findById(1L)).thenReturn(Optional.of(published));
        when(repository.findById(2L))
                .thenReturn(Optional.of(word(2L, "hidden", "noun", VocabularyStatus.DRAFT)));

        assertThat(service.searchPublished("xin", "phrase"))
                .extracting(response -> response.id())
                .containsExactly(1L);
        assertThat(service.findPublishedById(1L).word()).isEqualTo("xin chào");
        assertThatThrownBy(() -> service.findPublishedById(2L))
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(LearningException.Kind.NOT_FOUND));
    }

    // Trường hợp: Từ khóa 201 ký tự, tìm trang từ công khai và lọc từ A1/FOOD/noun.
    // Mong đợi: Từ khóa dài báo INVALID; repository nhận đúng bộ lọc PUBLISHED và kết quả trả đúng ID.
    @Test
    void searchPageRejectsOversizedKeywordAndDelegatesPublishedFilter() {
        assertThatThrownBy(() -> service.searchPage("x".repeat(201), 0, 20, false))
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(LearningException.Kind.INVALID));

        when(repository.searchPage(
                        "xin", VocabularyStatus.PUBLISHED, null, null, null, -1, 500, true, false))
                .thenReturn(new PageImpl<>(List.of(word(1L, "xin", "verb", VocabularyStatus.PUBLISHED))));
        assertThat(service.searchPage("xin", -1, 500, true).getContent()).hasSize(1);
        verify(repository).searchPage(
                "xin", VocabularyStatus.PUBLISHED, null, null, null, -1, 500, true, false);

        when(repository.searchPage(
                        "", VocabularyStatus.PUBLISHED, "noun", "A1", "FOOD", 0, 20, false, false))
                .thenReturn(new PageImpl<>(List.of(word(2L, "phở", "noun", VocabularyStatus.PUBLISHED))));
        assertThat(service.searchPage("", "A1", "FOOD", "noun", 0, 20, false).getContent())
                .extracting(response -> response.id())
                .containsExactly(2L);
        verify(repository).searchPage(
                "", VocabularyStatus.PUBLISHED, "noun", "A1", "FOOD", 0, 20, false, false);
    }

    // Trường hợp: Từ "chào" có loại từ khác, liên kết "xin chào" có ID và "vắng" không có bản ghi.
    // Mong đợi: Trả ID 2 cho loại từ khác, danh sách liên quan có ID 3 và null đúng thứ tự.
    @Test
    @SuppressWarnings("unchecked")
    void linksReturnsOtherPartsOfSpeechAndResolvesRelatedWordIds() {
        var source = word(1L, "chào", "verb", VocabularyStatus.PUBLISHED);
        source.setLexicalData(
                DictionaryMetadata.encode(
                        new DictionaryMetadata.Lexical(
                                List.of(),
                                List.of(
                                        new DictionaryMetadata.RelatedWord("xin chào", "related", "greeting"),
                                        new DictionaryMetadata.RelatedWord("vắng", "opposite", null)),
                                List.of(),
                                List.of())));
        var sameSpelling = word(2L, "chào", "noun", VocabularyStatus.PUBLISHED);
        var relatedTarget = word(3L, "xin chào", "phrase", VocabularyStatus.PUBLISHED);

        when(repository.findById(1L)).thenReturn(Optional.of(source));
        when(repository.findByWordIgnoreCaseAndStatusOrderByPartOfSpeechAscIdAsc(
                        "chào", VocabularyStatus.PUBLISHED))
                .thenReturn(List.of(source, sameSpelling));
        when(repository.findByWordIgnoreCaseAndStatusOrderByPartOfSpeechAscIdAsc(
                        "xin chào", VocabularyStatus.PUBLISHED))
                .thenReturn(List.of(relatedTarget));
        when(repository.findByWordIgnoreCaseAndStatusOrderByPartOfSpeechAscIdAsc(
                        "vắng", VocabularyStatus.PUBLISHED))
                .thenReturn(List.of());

        var result = service.links(1L);
        var family = (List<java.util.Map<String, Object>>) result.get("otherPartsOfSpeech");
        var related = (List<java.util.Map<String, Object>>) result.get("relatedWords");

        assertThat(family).singleElement().satisfies(row -> assertThat(row.get("id")).isEqualTo(2L));
        assertThat(related).extracting(row -> row.get("id")).containsExactly(3L, null);
    }

    // Trường hợp: Lấy liên kết của từ DRAFT.
    // Mong đợi: Dịch vụ báo LearningException loại NOT_FOUND.
    @Test
    void linksRejectsDraftWord() {
        when(repository.findById(9L))
                .thenReturn(Optional.of(word(9L, "hidden", "noun", VocabularyStatus.DRAFT)));
        assertThatThrownBy(() -> service.links(9L))
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(LearningException.Kind.NOT_FOUND));
    }

    private static VocabularyWord word(
            long id, String text, String part, VocabularyStatus status) {
        var word = new VocabularyWord();
        word.setId(id);
        word.setWord(text);
        word.setPartOfSpeech(part);
        word.setStatus(status);
        return word;
    }
}
