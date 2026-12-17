package com.sep490.backend.modules.vocabulary.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.course.enums.CourseStatus;
import com.sep490.backend.modules.learning.course.model.Course;
import com.sep490.backend.modules.learning.course.repository.CourseRepository;
import com.sep490.backend.modules.learning.lesson.model.Lesson;
import com.sep490.backend.modules.learning.lesson.repository.LessonRepository;
import com.sep490.backend.modules.learning.lesson.entity.LessonJpaEntity;
import com.sep490.backend.modules.learning.progress.service.AchievementService;
import com.sep490.backend.modules.learning.progress.service.LearnerAccess;
import com.sep490.backend.modules.learning.progress.service.UserProgressService;
import com.sep490.backend.modules.vocabulary.dto.request.VocabularyNotebookRequest;
import com.sep490.backend.modules.vocabulary.entity.VocabularyMeaning;
import com.sep490.backend.modules.vocabulary.entity.VocabularyNotebookEntry;
import com.sep490.backend.modules.vocabulary.entity.VocabularyReviewState;
import com.sep490.backend.modules.vocabulary.entity.VocabularyWord;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.repository.VocabularyNotebookRepository;
import com.sep490.backend.modules.vocabulary.repository.VocabularyRepository;
import com.sep490.backend.modules.vocabulary.repository.VocabularyReviewStateRepository;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

/**
 * Kiểm thử nghiệp vụ sổ tay từ vựng bằng các repository và dịch vụ mock.
 * Loại kiểm thử: Unit Test. Bao gồm tìm kiếm, liên kết từ gốc, quyền sở hữu,
 * huy hiệu/XP, gắn bài học và trạng thái ôn tập.
 */
class VocabularyNotebookServiceTests {
    private VocabularyNotebookRepository entries;
    private EntityManager em;
    private VocabularyRepository catalog;
    private VocabularyReviewStateRepository reviews;
    private LessonRepository lessons;
    private CourseRepository courses;
    private LearnerAccess access;
    private UserRepository users;
    private AchievementService achievements;
    private UserProgressService progress;
    private VocabularyNotebookService service;
    private final Instant now = Instant.parse("2026-11-10T00:00:00Z");

    @BeforeEach
    void setUp() {
        entries = mock(VocabularyNotebookRepository.class);
        em = mock(EntityManager.class);
        catalog = mock(VocabularyRepository.class);
        reviews = mock(VocabularyReviewStateRepository.class);
        lessons = mock(LessonRepository.class);
        courses = mock(CourseRepository.class);
        access = mock(LearnerAccess.class);
        users = mock(UserRepository.class);
        achievements = mock(AchievementService.class);
        progress = mock(UserProgressService.class);
        service =
                new VocabularyNotebookService(
                        entries, em, catalog, reviews, lessons, courses,
                        access, Clock.fixed(now, ZoneOffset.UTC), users, achievements, progress);

        when(entries.saveAndFlush(any(VocabularyNotebookEntry.class)))
                .thenAnswer(
                        invocation -> {
                            VocabularyNotebookEntry saved = invocation.getArgument(0);
                            if (saved.getId() == null) saved.setId(100L);
                            return saved;
                        });
    }

    // Trường hợp: Tìm bằng từ khóa dài 201 ký tự và từ khóa có khoảng trắng thừa khi chưa có lịch ôn.
    // Mong đợi: Từ khóa dài báo INVALID; repository nhận "xin" và kết quả có trạng thái NEW.
    @Test
    void searchValidatesLengthTrimsKeywordAndMapsNewReviewState() {
        assertKind(
                () -> service.search(7L, "x".repeat(201), null, null),
                LearningException.Kind.INVALID);

        var entry = entry(1L, 7L, null, null);
        when(entries.search(7L, "xin", null, null)).thenReturn(List.of(entry));
        when(reviews.findById(1L)).thenReturn(Optional.empty());

        var result = service.search(7L, "  xin  ", null, null);

        verify(entries).search(7L, "xin", null, null);
        assertThat(result).singleElement()
                .satisfies(response -> assertThat(response.review().memoryStatus()).isEqualTo("NEW"));
    }

    // Trường hợp: Phân trang hai từ có trạng thái ôn tập và yêu cầu luyện tập 51 thẻ.
    // Mong đợi: Tải trạng thái theo một lô hai ID; trang có hai từ và giới hạn 51 báo INVALID.
    @Test
    void pageLoadsReviewStatesInOneBatchAndPracticeUsesBoundedPage() {
        var first = entry(1L, 7L, null, null);
        var second = entry(2L, 7L, null, null);
        when(entries.searchPage(eq(7L), eq("xin"), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(first, second)));
        var firstState = reviewState(1, now);
        firstState.setId(1L);
        var secondState = reviewState(3, now);
        secondState.setId(2L);
        when(reviews.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(firstState, secondState));

        var result = service.page(7L, " xin ", null, null, 0, 20);

        assertThat(result.getContent()).hasSize(2);
        verify(reviews).findAllById(List.of(1L, 2L));
        assertKind(() -> service.practice(7L, 51), LearningException.Kind.INVALID);
    }

    // Trường hợp: Tìm từ đã lưu theo từ gốc ID 10 cho chủ sở hữu và người dùng khác.
    // Mong đợi: Chủ sở hữu nhận liên kết ID 10; người khác nhận NOT_FOUND.
    @Test
    void findsSavedEntryDirectlyByMasterVocabulary() {
        var saved = entry(1L, 7L, master(10L, "xin", "hello", VocabularyStatus.PUBLISHED), null);
        when(entries.findByUser_IdAndMasterVocabulary_Id(7L, 10L))
                .thenReturn(Optional.of(saved));
        when(reviews.findAllById(List.of(1L))).thenReturn(List.of());

        assertThat(service.findByMasterVocabulary(7L, 10L).masterVocabularyId())
                .isEqualTo(10L);
        assertKind(
                () -> service.findByMasterVocabulary(8L, 10L),
                LearningException.Kind.NOT_FOUND);
    }

    // Trường hợp: Lưu từ thủ công có khoảng trắng thừa, rồi thêm lại cùng từ khác chữ hoa.
    // Mong đợi: Chuẩn hóa nội dung, tạo lúc đồng hồ cố định, gọi cấp huy hiệu/5 XP; lần thêm trùng báo CONFLICT.
    @Test
    void addManualEntryTrimsFieldsAndAwardsBadgeAfterSaving() {
        var user = user(7L);
        when(em.getReference(User.class, 7L)).thenReturn(user);
        when(entries.countByUser(7L)).thenReturn(12);
        when(users.findById(7L)).thenReturn(Optional.of(user));

        var response = service.add(7L, request(null, "  xin chào  ", "  hello  ", null));

        assertThat(response.word()).isEqualTo("xin chào");
        assertThat(response.meaning()).isEqualTo("hello");
        assertThat(response.pronunciation()).isEqualTo("/sin chow/");
        assertThat(response.createdAt()).isEqualTo(now);
        verify(achievements).checkAndAwardBadges(user, "VOCAB_LEARNED", 12);
        verify(progress).awardXpOnce(eq(user), eq("VOCAB_LEARNED"), eq(5), eq("Lưu từ vựng: xin chào"));

        when(entries.existsByUser_IdAndWordIgnoreCase(7L, "XIN CHÀO")).thenReturn(true);
        assertKind(
                () -> service.add(7L, request(null, "  XIN CHÀO  ", "hello again", null)),
                LearningException.Kind.CONFLICT);
    }

    // Trường hợp: Thêm từ gốc không tồn tại, chưa xuất bản, sai từ/nghĩa hoặc đã nằm trong sổ tay.
    // Mong đợi: Hai trường hợp đầu báo NOT_FOUND, hai trường hợp sai dữ liệu báo INVALID, trùng liên kết báo CONFLICT.
    @Test
    void addMasterEntryRequiresPublishedMatchingAndUniqueMaster() {
        when(catalog.findById(10L)).thenReturn(Optional.empty());
        assertKind(
                () -> service.add(7L, request(null, "xin chào", "hello", 10L)),
                LearningException.Kind.NOT_FOUND);

        when(catalog.findById(10L))
                .thenReturn(Optional.of(master(10L, "xin chào", "hello", VocabularyStatus.DRAFT)));
        assertKind(
                () -> service.add(7L, request(null, "xin chào", "hello", 10L)),
                LearningException.Kind.NOT_FOUND);

        var published = master(10L, "xin chào", "hello", VocabularyStatus.PUBLISHED);
        when(catalog.findById(10L)).thenReturn(Optional.of(published));
        assertKind(
                () -> service.add(7L, request(null, "different", "hello", 10L)),
                LearningException.Kind.INVALID);
        assertKind(
                () -> service.add(7L, request(null, "xin chào", "different", 10L)),
                LearningException.Kind.INVALID);

        when(entries.findByUser_IdAndMasterVocabulary_Id(7L, 10L))
                .thenReturn(Optional.of(entry(1L, 7L, published, null)));
        assertKind(
                () -> service.add(7L, request(null, "xin chào", "hello", 10L)),
                LearningException.Kind.CONFLICT);
    }

    // Trường hợp: Gắn nghĩa chuẩn "bean curd" vào "đậu phụ" và thử từ/nghĩa biến thể vùng miền.
    // Mong đợi: Nghĩa chuẩn được lưu với ID từ gốc 10; hai biến thể báo INVALID.
    @Test
    void masterNotebookAcceptsAnotherCanonicalMeaningButRejectsRegionalWordAndMeaning() {
        var published = master(10L, "đậu phụ", "tofu", VocabularyStatus.PUBLISHED);
        var alternative = new VocabularyMeaning();
        alternative.setVocabulary(published);
        alternative.setTranslationEn("bean curd");
        published.getMeanings().add(alternative);
        when(catalog.findById(10L)).thenReturn(Optional.of(published));
        when(catalog.getReferenceById(10L)).thenReturn(published);
        when(em.getReference(User.class, 7L)).thenReturn(user(7L));

        var saved = service.add(7L, request(null, "đậu phụ", "bean curd", 10L));
        assertThat(saved.masterVocabularyId()).isEqualTo(10L);
        assertThat(saved.meaning()).isEqualTo("bean curd");
        verify(entries).saveAndFlush(org.mockito.ArgumentMatchers.argThat(
                entry -> entry.getMasterVocabulary().getId().equals(10L)));

        assertKind(() -> service.add(7L, request(null, "đậu hũ", "tofu", 10L)),
                LearningException.Kind.INVALID);
        assertKind(() -> service.add(7L, request(null, "đậu phụ", "Southern tofu", 10L)),
                LearningException.Kind.INVALID);
    }

    // Trường hợp: Sửa từ đã liên kết với từ gốc để đổi ID liên kết, cách viết hoặc nghĩa.
    // Mong đợi: Cả ba thay đổi đều báo INVALID.
    @Test
    void updateCannotChangeMasterLinkWordOrMeaning() {
        var master = master(10L, "xin chào", "hello", VocabularyStatus.PUBLISHED);
        var existing = entry(1L, 7L, master, null);
        when(entries.findByIdAndUserId(1L, 7L)).thenReturn(Optional.of(existing));

        assertKind(
                () -> service.update(7L, 1L, request(null, "xin chào", "hello", 11L)),
                LearningException.Kind.INVALID);
        assertKind(
                () -> service.update(7L, 1L, request(null, "changed", "hello", 10L)),
                LearningException.Kind.INVALID);
        assertKind(
                () -> service.update(7L, 1L, request(null, "xin chào", "changed", 10L)),
                LearningException.Kind.INVALID);
    }

    // Trường hợp: Gắn từ vào bài học không tồn tại, chưa xuất bản và bài học công khai của khóa 5.
    // Mong đợi: Hai trường hợp đầu báo NOT_FOUND; trường hợp cuối yêu cầu xác minh ghi danh.
    @Test
    void assigningLessonRequiresPublishedLessonAndEnrollment() {
        when(em.getReference(User.class, 7L)).thenReturn(user(7L));
        when(lessons.findById(99L)).thenReturn(Optional.empty());
        assertKind(
                () -> service.add(7L, request(99L, "word", "meaning", null)),
                LearningException.Kind.NOT_FOUND);

        var unpublished = new Lesson(99L, 5L, "Lesson", null, 1, null, null, null, 10, false);
        when(lessons.findById(99L)).thenReturn(Optional.of(unpublished));
        assertKind(
                () -> service.add(7L, request(99L, "word", "meaning", null)),
                LearningException.Kind.NOT_FOUND);

        var published = new Lesson(99L, 5L, "Lesson", null, 1, null, null, null, 10, true);
        var lessonEntity = new LessonJpaEntity();
        lessonEntity.setId(99L);
        when(lessons.findById(99L)).thenReturn(Optional.of(published));
        when(em.getReference(LessonJpaEntity.class, 99L)).thenReturn(lessonEntity);

        service.add(7L, request(99L, "word", "meaning", null));

        verify(access).requireEnrollment(7L, 5L, false);
    }

    // Trường hợp: Ghi từ thành công nhưng bước đếm từ để cấp huy hiệu phát sinh lỗi.
    // Mong đợi: Từ vẫn được lưu với ID 100 và repository nhận lời gọi saveAndFlush.
    @Test
    void badgeFailureDoesNotRollbackSavedNotebookEntry() {
        var user = user(7L);
        when(em.getReference(User.class, 7L)).thenReturn(user);
        when(entries.countByUser(7L)).thenThrow(new IllegalStateException("badge unavailable"));

        // Badge evaluation is deliberately best-effort; the vocabulary save remains successful.
        assertThat(service.add(7L, request(null, "word", "meaning", null)).id()).isEqualTo(100L);
        verify(entries).saveAndFlush(any(VocabularyNotebookEntry.class));
    }

    // Trường hợp: Người dùng 8 đọc, sửa và xóa từ ID 1 không thuộc sở hữu.
    // Mong đợi: Cả ba thao tác đều báo NOT_FOUND.
    @Test
    void ownershipProtectsGetUpdateAndDelete() {
        when(entries.findByIdAndUserId(1L, 8L)).thenReturn(Optional.empty());
        assertKind(() -> service.get(8L, 1L), LearningException.Kind.NOT_FOUND);
        assertKind(
                () -> service.update(8L, 1L, request(null, "word", "meaning", null)),
                LearningException.Kind.NOT_FOUND);
        assertKind(() -> service.delete(8L, 1L), LearningException.Kind.NOT_FOUND);
    }

    // Trường hợp: Hiển thị trạng thái ôn của từ có 0, 1 và 3 lần lặp tại các thời điểm đến hạn khác nhau.
    // Mong đợi: LEARNING chưa đến hạn, REVIEW đến hạn và MASTERED đến hạn.
    @Test
    void responseMapsLearningReviewAndMasteredStatesAtTheirBoundaries() {
        var learning = entry(1L, 7L, null, null);
        var review = entry(2L, 7L, null, null);
        var mastered = entry(3L, 7L, null, null);
        when(reviews.findById(1L)).thenReturn(Optional.of(reviewState(0, now.plusSeconds(60))));
        when(reviews.findById(2L)).thenReturn(Optional.of(reviewState(1, now)));
        when(reviews.findById(3L)).thenReturn(Optional.of(reviewState(3, now.minusSeconds(60))));

        // 0 lan dung lai van dang hoc; 1-2 lan la on tap; tu 3 lan la da nam vung.
        assertThat(service.response(learning).review().memoryStatus()).isEqualTo("LEARNING");
        assertThat(service.response(learning).review().due()).isFalse();
        assertThat(service.response(review).review().memoryStatus()).isEqualTo("REVIEW");
        assertThat(service.response(review).review().due()).isTrue();
        assertThat(service.response(mastered).review().memoryStatus()).isEqualTo("MASTERED");
        assertThat(service.response(mastered).review().due()).isTrue();
    }

    /** DEF-ST-04: the response reports the XP really granted, so the UI never claims XP it did not give. */
    // Trường hợp: Lưu hai từ khi dịch vụ cấp 5 XP rồi 0 XP do đạt giới hạn.
    // Mong đợi: Phản hồi báo đúng 5 XP và 0 XP thực nhận.
    @Test
    void addReportsActualXpGrantedIncludingZeroWhenCapped() {
        var user = user(7L);
        when(em.getReference(User.class, 7L)).thenReturn(user);
        when(users.findById(7L)).thenReturn(Optional.of(user));
        when(progress.awardXpOnce(eq(user), eq("VOCAB_LEARNED"), eq(5), anyString())).thenReturn(5, 0);

        assertThat(service.add(7L, request(null, "cảm ơn", "thank you", null)).xpAwarded()).isEqualTo(5);
        assertThat(service.add(7L, request(null, "tạm biệt", "goodbye", null)).xpAwarded()).isZero();
    }

    // Trường hợp: Từ sổ tay liên kết bài học/khóa học và audio của từ gốc đã xuất bản; sau đó từ gốc về DRAFT.
    // Mong đợi: Trả đúng thông tin bài/khóa và URL audio lúc công khai; bản nháp không để lộ URL.
    @Test
    void responseEnrichesLessonCourseAndOnlyExposesPublishedMasterAudio() {
        var lessonEntity = new LessonJpaEntity();
        lessonEntity.setId(99L);
        var master = master(10L, "xin chào", "hello", VocabularyStatus.PUBLISHED);
        var entry = entry(1L, 7L, master, lessonEntity);
        var lesson = new Lesson(99L, 5L, "Chào hỏi", null, 1, null, null, null, 10, true);
        var course = new Course(5L, "Tiếng Việt A1", null, null, "A1", 60, CourseStatus.PUBLISHED);
        master.setAudioUrl("https://cdn.test/xin-chao.mp3");
        when(lessons.findById(99L)).thenReturn(Optional.of(lesson));
        when(courses.findById(5L)).thenReturn(Optional.of(course));
        when(catalog.findById(10L)).thenReturn(Optional.of(master));

        var response = service.response(entry);

        assertThat(response.lessonId()).isEqualTo(99L);
        assertThat(response.lessonTitle()).isEqualTo("Chào hỏi");
        assertThat(response.courseId()).isEqualTo(5L);
        assertThat(response.courseTitle()).isEqualTo("Tiếng Việt A1");
        assertThat(response.audioUrl()).isEqualTo("https://cdn.test/xin-chao.mp3");

        // Neu ban master bi ha ve DRAFT, API khong duoc lam ro ri audio cua noi dung chua xuat ban.
        master.setStatus(VocabularyStatus.DRAFT);
        assertThat(service.response(entry).audioUrl()).isNull();
    }

    private static VocabularyNotebookRequest request(
            Long lessonId, String word, String meaning, Long masterId) {
        return new VocabularyNotebookRequest(
                lessonId, word, meaning, " /sin chow/ ", " example ", " note ", masterId);
    }

    private static VocabularyWord master(
            long id, String text, String translation, VocabularyStatus status) {
        var word = new VocabularyWord();
        word.setId(id);
        word.setWord(text);
        word.setPartOfSpeech("phrase");
        word.setStatus(status);
        var meaning = new VocabularyMeaning();
        meaning.setVocabulary(word);
        meaning.setTranslationEn(translation);
        word.getMeanings().add(meaning);
        return word;
    }

    private static VocabularyNotebookEntry entry(
            long id, long userId, VocabularyWord master, LessonJpaEntity lesson) {
        var entry = new VocabularyNotebookEntry();
        entry.setId(id);
        entry.setUser(user(userId));
        entry.setMasterVocabulary(master);
        entry.setLesson(lesson);
        entry.setWord(master == null ? "word" : master.getWord());
        entry.setMeaning(master == null ? "meaning" : "hello");
        entry.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
        return entry;
    }

    private static User user(long id) {
        var user = new User();
        user.setId(id);
        return user;
    }

    private static VocabularyReviewState reviewState(int repetitions, Instant nextReviewAt) {
        var state = new VocabularyReviewState();
        state.setRepetitionCount(repetitions);
        state.setIntervalMinutes(60);
        state.setLastReviewedAt(Instant.parse("2026-11-09T00:00:00Z"));
        state.setNextReviewAt(nextReviewAt);
        return state;
    }

    private static void assertKind(Runnable action, LearningException.Kind expected) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(expected));
    }
}
