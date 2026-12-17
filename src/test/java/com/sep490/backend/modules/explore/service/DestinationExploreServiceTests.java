package com.sep490.backend.modules.explore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.ai.entity.AiScenario;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import com.sep490.backend.modules.culture.entity.CultureArticle;
import com.sep490.backend.modules.culture.repository.CultureArticleRepository;
import com.sep490.backend.modules.explore.dto.request.DestinationExploreContentRequest;
import com.sep490.backend.modules.explore.entity.Destination;
import com.sep490.backend.modules.explore.entity.DestinationVocabulary;
import com.sep490.backend.modules.explore.entity.enums.DestinationStatus;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.repository.DestinationRepository;
import com.sep490.backend.modules.explore.repository.DestinationVocabularyRepository;
import com.sep490.backend.modules.vocabulary.entity.VocabularyWord;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.service.VocabularyManagementService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

/**
 * Kiểm thử dịch vụ nội dung gắn với điểm đến trong Explore.
 * Loại kiểm thử: Unit Test với repository/JDBC giả lập.
 * Bao gồm lọc công khai, xác thực liên kết, khóa học trực tiếp và biến thể vùng miền.
 */
class DestinationExploreServiceTests {
    private DestinationRepository destinations;
    private DestinationVocabularyRepository links;
    private VocabularyManagementService words;
    private RegionalVocabularyManagementService adminRegional;
    private AiScenarioRepository scenarios;
    private CultureArticleRepository cultures;
    private RegionalVocabularyService regional;
    private JdbcTemplate jdbc;
    private EntityManager em;
    private DestinationExploreService service;

    @BeforeEach
    void setUp() {
        destinations = mock(DestinationRepository.class);
        links = mock(DestinationVocabularyRepository.class);
        words = mock(VocabularyManagementService.class);
        adminRegional = mock(RegionalVocabularyManagementService.class);
        scenarios = mock(AiScenarioRepository.class);
        cultures = mock(CultureArticleRepository.class);
        regional = mock(RegionalVocabularyService.class);
        jdbc = mock(JdbcTemplate.class);
        em = mock(EntityManager.class);
        service =
                new DestinationExploreService(
                        destinations, links, words, adminRegional, scenarios, cultures,
                        regional, jdbc, em);
        when(regional.forDestinationPage(any(), any(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));
    }

    // Trường hợp: Đọc nội dung của điểm đến DRAFT ở chế độ công khai và quản trị.
    // Mong đợi: Công khai báo NOT_FOUND; quản trị vẫn đọc được danh sách từ rỗng.
    @Test
    void publicContentHidesDraftDestinationWhileManagementCanReadIt() {
        var draft = destination(1L, DestinationStatus.DRAFT);
        when(destinations.findById(1L)).thenReturn(Optional.of(draft));

        assertKind(() -> service.content(1L, false), LearningException.Kind.NOT_FOUND);
        assertThat(service.content(1L, true).vocabulary()).isEmpty();
    }

    // Trường hợp: Điểm đến đã xuất bản gắn từ nháp, kịch bản AI chưa active và mục hợp lệ.
    // Mong đợi: Công khai chỉ trả từ ID 10, kịch bản active, bài văn hóa xuất bản;
    // dịch vụ vùng miền chỉ nhận từ được phép hiển thị.
    @Test
    void publicContentFiltersDraftWordsAndInactiveScenariosButPreservesOrder() {
        var publishedDestination = destination(1L, DestinationStatus.PUBLISHED);
        var publishedWord = word(10L, "xin", VocabularyStatus.PUBLISHED);
        var draftWord = word(11L, "hidden", VocabularyStatus.DRAFT);
        when(destinations.findById(1L)).thenReturn(Optional.of(publishedDestination));
        when(links.findByDestinationIdOrderByDisplayOrderAscIdAsc(1L))
                .thenReturn(List.of(link(1L, publishedWord, 0), link(1L, draftWord, 1)));
        when(jdbc.queryForList(anyString(), eq(String.class), eq(1L), eq("SCENARIO")))
                .thenReturn(List.of("active", "inactive"));
        when(jdbc.queryForList(anyString(), eq(String.class), eq(1L), eq("CULTURE")))
                .thenReturn(List.of("culture-1"));
        var culture = new CultureArticle();
        culture.setId("culture-1");
        culture.setStatus("PUBLISHED");
        when(cultures.findAllById(List.of("culture-1"))).thenReturn(List.of(culture));
        var active = scenario("active", "ACTIVE");
        var inactive = scenario("inactive", "DRAFT");
        when(scenarios.findAllById(List.of("active", "inactive")))
                .thenReturn(List.of(inactive, active));

        var response = service.content(1L, false);

        assertThat(response.vocabulary()).extracting(row -> row.id()).containsExactly(10L);
        assertThat(response.scenarios()).extracting(row -> row.id()).containsExactly("active");
        assertThat(response.cultureIds()).containsExactly("culture-1");
        verify(regional).forDestinationPage(List.of(10L), VietnamRegion.NORTH, 0);
    }

    // Trường hợp: Liên kết văn hóa có mục xuất bản, nháp và ID đã mất.
    // Mong đợi: Công khai giữ thứ tự hai mục xuất bản; quản trị thấy thêm mục nháp,
    // nhưng cả hai không trả ID không tồn tại.
    @Test
    void publicContentOnlyReturnsExistingPublishedCulturesInSavedOrder() {
        var publishedDestination = destination(1L, DestinationStatus.PUBLISHED);
        when(destinations.findById(1L)).thenReturn(Optional.of(publishedDestination));
        when(jdbc.queryForList(anyString(), eq(String.class), eq(1L), eq("CULTURE")))
                .thenReturn(List.of("published-b", "draft", "missing", "published-a"));

        var publishedA = culture("published-a", "PUBLISHED");
        var publishedB = culture("published-b", "PUBLISHED");
        var draft = culture("draft", "DRAFT");
        when(cultures.findAllById(List.of("published-b", "draft", "missing", "published-a")))
                .thenReturn(List.of(publishedA, draft, publishedB));

        assertThat(service.content(1L, false).cultureIds())
                .containsExactly("published-b", "published-a");
        assertThat(service.content(1L, true).cultureIds())
                .containsExactly("published-b", "draft", "published-a");
    }

    // Trường hợp: Lưu liên kết khi điểm đến thiếu hoặc có từ vựng ID lặp.
    // Mong đợi: Báo NOT_FOUND/INVALID trước khi xóa liên kết cũ.
    @Test
    void saveRejectsMissingDestinationAndDuplicateReferencesBeforeMutation() {
        var request = new DestinationExploreContentRequest(List.of(10L, 10L), List.of(), List.of());
        when(em.find(Destination.class, 1L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(null);
        assertKind(() -> service.save(1L, request), LearningException.Kind.NOT_FOUND);

        when(em.find(Destination.class, 1L, LockModeType.PESSIMISTIC_WRITE))
                .thenReturn(destination(1L, DestinationStatus.DRAFT));
        assertKind(() -> service.save(1L, request), LearningException.Kind.INVALID);
        verify(links, never()).deleteAll(any());
    }

    // Trường hợp: Liên kết đến từ vựng/kịch bản không tồn tại hoặc bài văn hóa DRAFT.
    // Mong đợi: Mỗi yêu cầu báo NOT_FOUND.
    @Test
    void saveRejectsMissingWordScenarioAndUnpublishedCulture() {
        when(em.find(Destination.class, 1L, LockModeType.PESSIMISTIC_WRITE))
                .thenReturn(destination(1L, DestinationStatus.DRAFT));

        var missingWord = new DestinationExploreContentRequest(List.of(10L), List.of(), List.of());
        when(words.findExistingWords(List.of(10L))).thenReturn(List.of());
        assertKind(() -> service.save(1L, missingWord), LearningException.Kind.NOT_FOUND);

        var word = word(10L, "xin", VocabularyStatus.DRAFT);
        when(words.findExistingWords(List.of(10L))).thenReturn(List.of(word));
        var missingScenario =
                new DestinationExploreContentRequest(List.of(10L), List.of(), List.of("missing"));
        when(scenarios.findAllById(List.of("missing"))).thenReturn(List.of());
        assertKind(() -> service.save(1L, missingScenario), LearningException.Kind.NOT_FOUND);

        var article = new CultureArticle();
        article.setId("draft-culture");
        article.setStatus("DRAFT");
        var unpublishedCulture =
                new DestinationExploreContentRequest(List.of(10L), List.of("draft-culture"), List.of());
        when(cultures.findAllById(List.of("draft-culture"))).thenReturn(List.of(article));
        assertKind(() -> service.save(1L, unpublishedCulture), LearningException.Kind.NOT_FOUND);
    }

    // Trường hợp: Gắn khóa ARCHIVED rồi gắn hai khóa PUBLISHED/DRAFT vào điểm đến.
    // Mong đợi: Khóa lưu trữ báo CONFLICT trước khi xóa; yêu cầu hợp lệ ghi
    // liên kết khóa theo thứ tự mà không xóa liên kết bài học của điểm đến.
    @Test
    void saveUpdatesCourseDestinationsWithoutWipingLessonLinksAndRejectsArchivedCourse() {
        var draft = destination(1L, DestinationStatus.DRAFT);
        when(destinations.findById(1L)).thenReturn(Optional.of(draft));
        when(em.find(Destination.class, 1L, LockModeType.PESSIMISTIC_WRITE))
                .thenReturn(draft);

        when(jdbc.queryForList("SELECT status FROM courses WHERE id=?", String.class, 40L))
                .thenReturn(List.of("ARCHIVED"));
        var archivedCourseReq =
                new DestinationExploreContentRequest(List.of(), List.of(), List.of(), null, List.of(40L));
        assertKind(() -> service.save(1L, archivedCourseReq), LearningException.Kind.CONFLICT);
        verify(jdbc, never()).update(eq("DELETE FROM course_destinations WHERE destination_id=?"), any(Object[].class));

        when(jdbc.queryForList("SELECT status FROM courses WHERE id=?", String.class, 41L))
                .thenReturn(List.of("PUBLISHED"));
        when(jdbc.queryForList("SELECT status FROM courses WHERE id=?", String.class, 42L))
                .thenReturn(List.of("DRAFT"));
        var validCourseReq =
                new DestinationExploreContentRequest(List.of(), List.of(), List.of(), null, List.of(41L, 42L));

        service.save(1L, validCourseReq);

        verify(jdbc).update("DELETE FROM course_destinations WHERE destination_id=?", 1L);
        verify(jdbc).update("INSERT INTO course_destinations(destination_id,course_id,display_order) VALUES(?,?,?)", 1L, 41L, 0);
        verify(jdbc).update("INSERT INTO course_destinations(destination_id,course_id,display_order) VALUES(?,?,?)", 1L, 42L, 1);
        verify(jdbc, never()).update(eq("DELETE FROM destination_lessons WHERE destination_id=?"), any(Object[].class));
    }

    // Trường hợp: Điểm đến có hai liên kết bài học và một liên kết khóa học trực tiếp.
    // Mong đợi: Trả hai ID bài học và khóa ID 41; inferredCourses rỗng,
    // không truy vấn khóa học suy ra từ destination_lessons.
    @Test
    void contentReturnsOnlyDirectCourseDestinationsAndEmptyInferredCourses() {
        var draft = destination(1L, DestinationStatus.DRAFT);
        when(destinations.findById(1L)).thenReturn(Optional.of(draft));
        when(jdbc.queryForList(
                        eq("SELECT lesson_id FROM destination_lessons WHERE destination_id=? ORDER BY display_order,id"),
                        eq(Long.class),
                        eq(1L)))
                .thenReturn(List.of(100L, 101L));
        var direct = new com.sep490.backend.modules.explore.dto.response.RelatedCourseLinksResponse.CourseLinkSummary(
                41L, "HN-01", "hanoi", "Hanoi", "Hà Nội", "A2", "PUBLISHED", null, 60, "DIRECT", 0, null);
        when(jdbc.query(
                        org.mockito.ArgumentMatchers.contains("FROM course_destinations cd"),
                        any(org.springframework.jdbc.core.RowMapper.class),
                        eq(1L)))
                .thenReturn(List.of(direct));

        var response = service.content(1L, true);

        assertThat(response.lessonIds()).containsExactly(100L, 101L);
        assertThat(response.courseIds()).containsExactly(41L);
        assertThat(response.courses()).containsExactly(direct);
        assertThat(response.inferredCourses()).isEmpty();
        verify(jdbc, never()).query(
                org.mockito.ArgumentMatchers.contains("FROM destination_lessons dl"),
                any(org.springframework.jdbc.core.RowMapper.class),
                eq(1L));
    }

    // Trường hợp: Tìm “heo” miền Nam có hai biến thể cùng từ gốc và một biến thể miền Bắc;
    // sau đó tìm mọi từ gốc với chuỗi tìm kiếm rỗng.
    // Mong đợi: Chế độ chỉ vùng miền gộp hai biến thể Nam vào ID 10;
    // chế độ mọi từ trả từ chung ID 30 không có biến thể.
    @Test
    void vocabularyCandidatesGroupVariantsPerMasterWithoutCrossRegionLeak() {
        var southPig =
                new com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse(
                        101L, 10L, "lợn", VietnamRegion.SOUTH, "heo", "con lợn", "pig",
                        null, null, null, null, null, null, VocabularyStatus.PUBLISHED, null, null);
        var southPigAlt =
                new com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse(
                        102L, 10L, "lợn", VietnamRegion.SOUTH, "con heo", "con lợn", "pig",
                        null, null, null, null, null, null, VocabularyStatus.PUBLISHED, null, null);
        var northBowl =
                new com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse(
                        201L, 20L, "bát", VietnamRegion.NORTH, "bát", "cái bát", "bowl",
                        null, null, null, null, null, null, VocabularyStatus.PUBLISHED, null, null);

        when(regional.publishedInRegion(VietnamRegion.SOUTH, "heo"))
                .thenReturn(List.of(southPig, southPigAlt, northBowl));
        when(words.search("heo", VocabularyStatus.PUBLISHED, null)).thenReturn(List.of());
        when(regional.forDestination(List.of(10L), VietnamRegion.SOUTH))
                .thenReturn(List.of(southPig, southPigAlt, northBowl));
        var pigMaster = word(10L, "lợn", VocabularyStatus.PUBLISHED);
        when(words.findExistingWords(List.of(10L))).thenReturn(List.of(pigMaster));

        var regionalOnlyResult = service.vocabularyCandidates("heo", VietnamRegion.SOUTH, true);
        assertThat(regionalOnlyResult).hasSize(1);
        assertThat(regionalOnlyResult.getFirst().id()).isEqualTo(10L);
        assertThat(regionalOnlyResult.getFirst().word()).isEqualTo("lợn");
        assertThat(regionalOnlyResult.getFirst().regionalVariants())
                .extracting(v -> v.word())
                .containsExactly("heo", "con heo");
        assertThat(regionalOnlyResult.getFirst().regionalVariants())
                .allMatch(v -> v.region() == VietnamRegion.SOUTH);

        var sharedWord =
                new com.sep490.backend.modules.vocabulary.dto.response.VocabularyResponse(
                        30L, "cảm ơn", "cam on", "verb", null, VocabularyStatus.PUBLISHED, null, null, List.of(), null, null);
        when(words.search(null, VocabularyStatus.PUBLISHED, null)).thenReturn(List.of(sharedWord));
        when(regional.forDestination(any(), eq(VietnamRegion.SOUTH))).thenReturn(List.of());

        var allModeResult = service.vocabularyCandidates("", VietnamRegion.SOUTH, false);
        assertThat(allModeResult).singleElement().satisfies(item -> {
            assertThat(item.id()).isEqualTo(30L);
            assertThat(item.word()).isEqualTo("cảm ơn");
            assertThat(item.regionalVariants()).isEmpty();
        });
    }

    // Trường hợp: Danh sách từ gốc trùng ID và biến thể thuộc miền Trung/miền Bắc.
    // Mong đợi: Chỉ trả biến thể miền Trung một lần; vùng miền null trả rỗng.
    @Test
    void vocabularyVariantsFiltersStrictlyByDestinationRegion() {
        var centralVariant =
                new com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse(
                        301L, 10L, "lợn", VietnamRegion.CENTRAL, "con heo", "con lợn", "pig",
                        null, null, null, null, null, null, VocabularyStatus.PUBLISHED, null, null);
        var northVariant =
                new com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse(
                        302L, 10L, "lợn", VietnamRegion.NORTH, "lợn", "con lợn", "pig",
                        null, null, null, null, null, null, VocabularyStatus.PUBLISHED, null, null);
        when(regional.forDestination(List.of(10L, 20L), VietnamRegion.CENTRAL))
                .thenReturn(List.of(centralVariant, northVariant));

        assertThat(service.vocabularyVariants(List.of(10L, 10L, 20L), VietnamRegion.CENTRAL))
                .singleElement()
                .satisfies(v -> {
                    assertThat(v.region()).isEqualTo(VietnamRegion.CENTRAL);
                    assertThat(v.word()).isEqualTo("con heo");
                });
        assertThat(service.vocabularyVariants(List.of(10L), null)).isEmpty();
    }

    private static Destination destination(long id, DestinationStatus status) {
        var destination = new Destination();
        destination.setId(id);
        destination.setNameVi("Hà Nội");
        destination.setNameEn("Hanoi");
        destination.setSlug("ha-noi");
        destination.setRegion(VietnamRegion.NORTH);
        destination.setStatus(status);
        return destination;
    }

    private static VocabularyWord word(long id, String text, VocabularyStatus status) {
        var word = new VocabularyWord();
        word.setId(id);
        word.setWord(text);
        word.setPartOfSpeech("noun");
        word.setStatus(status);
        return word;
    }

    private static DestinationVocabulary link(long destinationId, VocabularyWord word, int order) {
        var link = new DestinationVocabulary();
        link.setDestinationId(destinationId);
        link.setVocabulary(word);
        link.setDisplayOrder(order);
        return link;
    }

    private static AiScenario scenario(String id, String status) {
        var scenario = new AiScenario();
        scenario.setId(id);
        scenario.setTitle(id);
        scenario.setStatus(status);
        return scenario;
    }

    private static CultureArticle culture(String id, String status) {
        var article = new CultureArticle();
        article.setId(id);
        article.setStatus(status);
        return article;
    }

    private static void assertKind(Runnable action, LearningException.Kind expected) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(expected));
    }
}
