/**
 * Nghiệp vụ nội dung liên kết của điểm đến (từ vựng, văn hóa, kịch bản, khóa học, bài học).
 */
package com.sep490.backend.modules.explore.service;

import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.modules.ai.entity.AiScenario;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import com.sep490.backend.modules.culture.repository.CultureArticleRepository;
import com.sep490.backend.modules.explore.dto.request.DestinationExploreContentRequest;
import com.sep490.backend.modules.explore.dto.response.DestinationExploreContentResponse;
import com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse;
import com.sep490.backend.modules.explore.dto.response.RelatedCourseLinksResponse;
import com.sep490.backend.modules.explore.entity.Destination;
import com.sep490.backend.modules.explore.entity.DestinationVocabulary;
import com.sep490.backend.modules.explore.entity.enums.DestinationStatus;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.mapper.DestinationMapper;
import com.sep490.backend.modules.explore.repository.DestinationRepository;
import com.sep490.backend.modules.explore.repository.DestinationVocabularyRepository;
import com.sep490.backend.modules.vocabulary.dto.response.VocabularyResponse;
import com.sep490.backend.modules.vocabulary.entity.VocabularyWord;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.service.VocabularyManagementService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** Doc noi dung kham pha doc lap voi tien do va phan thuong khoa hoc. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DestinationExploreService {
    private final DestinationRepository destinations;
    private final DestinationVocabularyRepository links;
    private final VocabularyManagementService words;
    private final RegionalVocabularyManagementService adminRegional;
    private final AiScenarioRepository scenarios;
    private final CultureArticleRepository cultureArticles;
    private final RegionalVocabularyService regional;
    private final JdbcTemplate jdbc;
    private final EntityManager em;

    /** Lay noi dung dia diem theo che do nguoi hoc hoac quan tri. */
    public DestinationExploreContentResponse content(long id, boolean management) {
        return content(id, management, 0);
    }

    /** Lay noi dung dia diem; nguoi hoc nhan 10 bien the vung mien moi trang. */
    public DestinationExploreContentResponse content(long id, boolean management, int regionalPage) {
        return content(id, management, regionalPage, null);
    }

    /** Lay noi dung dia diem; ho tro phan trang theo nhom vocabularyId khi truyen regionalGroupSize. */
    public DestinationExploreContentResponse content(
            long id, boolean management, int regionalPage, Integer regionalGroupSize) {
        Destination destination =
                destinations
                        .findById(id)
                        .orElseThrow(() -> LearningException.notFound("Destination"));
        if (!management && destination.getStatus() != DestinationStatus.PUBLISHED) {
            throw LearningException.notFound("Destination");
        }

        List<DestinationExploreContentResponse.Word> vocabulary = new ArrayList<>();
        List<Long> vocabularyIds = new ArrayList<>();
        for (DestinationVocabulary link :
                links.findByDestinationIdOrderByDisplayOrderAscIdAsc(id)) {
            VocabularyWord word = link.getVocabulary();
            if (management || word.getStatus() == VocabularyStatus.PUBLISHED) {
                var primaryMeaning =
                        word.getMeanings() == null || word.getMeanings().isEmpty()
                                ? null
                                : word.getMeanings().getFirst();
                vocabulary.add(
                        new DestinationExploreContentResponse.Word(
                                word.getId(),
                                word.getWord(),
                                word.getPronunciation(),
                                word.getStatus().name(),
                                List.of(),
                                word.getAudioUrl(),
                                primaryMeaning == null ? null : primaryMeaning.getDefinitionVi(),
                                primaryMeaning == null ? null : primaryMeaning.getTranslationEn(),
                                primaryMeaning == null ? null : primaryMeaning.getUsageNote()));
                vocabularyIds.add(word.getId());
            }
        }

        List<String> scenarioIds = references(id, "SCENARIO");
        Map<String, AiScenario> available = new HashMap<>();
        for (AiScenario scenario : scenarios.findAllById(scenarioIds)) {
            available.put(scenario.getId(), scenario);
        }
        List<DestinationExploreContentResponse.Scenario> scenarioRows = new ArrayList<>();
        for (String scenarioId : scenarioIds) {
            AiScenario scenario = available.get(scenarioId);
            if (scenario == null || (!management && !"ACTIVE".equals(scenario.getStatus()))) {
                continue;
            }
            scenarioRows.add(DestinationMapper.toScenarioResponse(scenario));
        }

        List<com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse> variants;
        int variantPage;
        int variantSize;
        long variantTotalElements;
        int variantTotalPages;
        if (management) {
            variants =
                    adminRegional.forDestination(
                            vocabularyIds, destination.getRegion(), false);
            if (!vocabularyIds.isEmpty() && destination.getRegion() != null) {
                Map<Long, List<RegionalVocabularyResponse>> variantsByMasterId =
                        groupByMasterForRegion(
                                regional.forDestination(vocabularyIds, destination.getRegion()),
                                destination.getRegion());
                vocabulary =
                        vocabulary.stream()
                                .map(
                                        w ->
                                                new DestinationExploreContentResponse.Word(
                                                        w.id(),
                                                        w.word(),
                                                        w.pronunciation(),
                                                        w.status(),
                                                        List.copyOf(
                                                                variantsByMasterId.getOrDefault(
                                                                        w.id(), List.of()))))
                                .toList();
            }
            variantPage = 0;
            variantSize = variants.size();
            variantTotalElements = variants.size();
            variantTotalPages = variants.isEmpty() ? 0 : 1;
        } else if (regionalGroupSize != null) {
            int pageSize = Math.clamp(regionalGroupSize, 1, 50);
            int totalGroups = vocabulary.size();
            int totalPages = totalGroups == 0 ? 0 : (int) Math.ceil((double) totalGroups / pageSize);
            int safePage = Math.max(regionalPage, 0);
            int from = Math.min(safePage * pageSize, totalGroups);
            int to = Math.min(from + pageSize, totalGroups);
            List<DestinationExploreContentResponse.Word> pagedVocabulary =
                    vocabulary.subList(from, to);
            List<Long> pagedIds = vocabularyIds.subList(from, to);
            vocabulary = new ArrayList<>(pagedVocabulary);
            variants =
                    pagedIds.isEmpty()
                            ? List.of()
                            : regional.forDestination(pagedIds, destination.getRegion());
            variantPage = safePage;
            variantSize = pageSize;
            variantTotalElements = totalGroups;
            variantTotalPages = totalPages;
        } else {
            var page = regional.forDestinationPage(vocabularyIds, destination.getRegion(), regionalPage);
            variants = page.getContent();
            variantPage = page.getNumber();
            variantSize = page.getSize();
            variantTotalElements = page.getTotalElements();
            variantTotalPages = page.getTotalPages();
        }
        List<String> cultureIds = visibleCultureIds(references(id, "CULTURE"), management);
        List<Long> lessonIds =
                jdbc.queryForList(
                        "SELECT lesson_id FROM destination_lessons WHERE destination_id=? ORDER BY display_order,id",
                        Long.class,
                        id);
        List<RelatedCourseLinksResponse.CourseLinkSummary> directCourses =
                directCourseSummaries(id, management);
        List<Long> courseIds =
                directCourses.stream()
                        .map(RelatedCourseLinksResponse.CourseLinkSummary::courseId)
                        .toList();
        return new DestinationExploreContentResponse(
                vocabulary,
                variants,
                variantPage,
                variantSize,
                variantTotalElements,
                variantTotalPages,
                cultureIds,
                scenarioRows,
                lessonIds,
                courseIds,
                directCourses,
                List.of());
    }

    private List<RelatedCourseLinksResponse.CourseLinkSummary> directCourseSummaries(
            long destinationId, boolean management) {
        String sql = "SELECT c.id courseId,c.code,c.slug,c.title,c.title_vi titleVi,c.level,c.status,"
                + "c.thumbnail_url thumbnailUrl,c.estimated_duration estimatedDuration "
                + "FROM course_destinations cd "
                + "JOIN courses c ON c.id=cd.course_id "
                + "WHERE cd.destination_id=?"
                + (management ? "" : " AND c.status='PUBLISHED'")
                + " ORDER BY cd.display_order,cd.id";
        return jdbc.query(
                sql,
                (rs, row) ->
                        new RelatedCourseLinksResponse.CourseLinkSummary(
                                rs.getLong("courseId"),
                                rs.getString("code"),
                                rs.getString("slug"),
                                rs.getString("title"),
                                rs.getString("titleVi"),
                                rs.getString("level"),
                                rs.getString("status"),
                                rs.getString("thumbnailUrl"),
                                (Integer) rs.getObject("estimatedDuration"),
                                "DIRECT",
                                0,
                                null),
                destinationId);
    }

    /**
     * Giu thu tu lien ket da luu, bo tham chieu da bi xoa va chi cong khai bai van hoa da
     * xuat ban.
     */
    private List<String> visibleCultureIds(List<String> ids, boolean management) {
        if (ids.isEmpty()) return List.of();
        var available =
                cultureArticles.findAllById(ids).stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        article -> article.getId(), article -> article));
        return ids.stream()
                .filter(
                        cultureId -> {
                            var article = available.get(cultureId);
                            return article != null
                                    && (management || "PUBLISHED".equals(article.getStatus()));
                        })
                .toList();
    }

    /** Kiem tra va luu cac lien ket theo dung thu tu trong request. */
    @Transactional
    public DestinationExploreContentResponse save(
            long id, DestinationExploreContentRequest request) {
        Destination destination = em.find(Destination.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (destination == null)
            throw LearningException.notFound("Destination");
        if (destination.getStatus() != DestinationStatus.DRAFT) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ điểm đến DRAFT mới được chỉnh sửa nội dung liên kết.");
        }
        unique(request.vocabularyIds());
        unique(request.cultureIds());
        unique(request.scenarioIds());
        if (request.lessonIds() != null) unique(request.lessonIds());
        if (request.courseIds() != null) unique(request.courseIds());
        var selected =
                words.findExistingWords(request.vocabularyIds()).stream()
                        .collect(java.util.stream.Collectors.toMap(VocabularyWord::getId, w -> w));
        if (selected.size() != request.vocabularyIds().size())
            throw LearningException.notFound("Vocabulary");
        if (scenarios.findAllById(request.scenarioIds()).size() != request.scenarioIds().size())
            throw LearningException.notFound("Scenario");
        var selectedCultures = cultureArticles.findAllById(request.cultureIds());
        if (selectedCultures.size() != request.cultureIds().size()
                || selectedCultures.stream()
                        .anyMatch(article -> !"PUBLISHED".equals(article.getStatus())))
            throw LearningException.notFound("Published culture article");
        if (request.lessonIds() != null) {
            for (Long lessonId : request.lessonIds()) {
                Long count = jdbc.queryForObject(
                        "SELECT COUNT(*) FROM lessons WHERE id=?", Long.class, lessonId);
                if (count == null || count == 0) throw LearningException.notFound("Lesson");
            }
        }
        if (request.courseIds() != null) {
            for (Long courseId : request.courseIds()) {
                List<String> statuses = jdbc.queryForList(
                        "SELECT status FROM courses WHERE id=?", String.class, courseId);
                if (statuses.isEmpty()) throw LearningException.notFound("Course");
                if ("ARCHIVED".equalsIgnoreCase(statuses.getFirst())) {
                    throw new LearningException(
                            LearningException.Kind.CONFLICT,
                            "Khóa học đã lưu trữ nên không thể liên kết.");
                }
            }
        }
        var previous =
                links.findByDestinationIdOrderByDisplayOrderAscIdAsc(id).stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        l -> l.getVocabulary().getId(), l -> l));
        links.deleteAll(
                previous.values().stream()
                        .filter(l -> !selected.containsKey(l.getVocabulary().getId()))
                        .toList());
        for (int i = 0; i < request.vocabularyIds().size(); i++) {
            long word = request.vocabularyIds().get(i);
            var link = previous.getOrDefault(word, new DestinationVocabulary());
            link.setDestinationId(id);
            link.setVocabulary(selected.get(word));
            link.setDisplayOrder(i);
            links.save(link);
        }
        links.flush();
        replace(id, "CULTURE", request.cultureIds());
        replace(id, "SCENARIO", request.scenarioIds());
        if (request.courseIds() != null) {
            jdbc.update("DELETE FROM course_destinations WHERE destination_id=?", id);
            for (int i = 0; i < request.courseIds().size(); i++) {
                jdbc.update(
                        "INSERT INTO course_destinations(destination_id,course_id,display_order) VALUES(?,?,?)",
                        id,
                        request.courseIds().get(i),
                        i);
            }
        }
        if (request.lessonIds() != null) {
            jdbc.update("DELETE FROM destination_lessons WHERE destination_id=?", id);
            for (int i = 0; i < request.lessonIds().size(); i++) {
                jdbc.update(
                        "INSERT INTO destination_lessons(destination_id,lesson_id,display_order,is_required) VALUES(?,?,?,TRUE)",
                        id,
                        request.lessonIds().get(i),
                        i);
            }
        }
        return content(id, true);
    }

    /** Lay bien the da xuat ban thuoc dung vung mien cho danh sach tu chuan. */
    public List<RegionalVocabularyResponse> vocabularyVariants(
            Collection<Long> vocabularyIds, VietnamRegion region) {
        if (region == null || vocabularyIds == null || vocabularyIds.isEmpty()) {
            return List.of();
        }
        List<Long> uniqueIds =
                vocabularyIds.stream().filter(wid -> wid != null && wid > 0).distinct().toList();
        if (uniqueIds.isEmpty()) {
            return List.of();
        }
        return regional.forDestination(uniqueIds, region).stream()
                .filter(v -> v.region() == region)
                .toList();
    }

    /**
     * Tim kiem tu vung chuan cho man hinh lien ket diem den theo 2 che do:
     * regionalOnly=true chi tra tu chuan co bien the da xuat ban thuoc vung hien tai;
     * regionalOnly=false tra tat ca tu chuan da xuat ban phu hop kem bien the cua vung (neu co).
     */
    public List<DestinationExploreContentResponse.Word> vocabularyCandidates(
            String keyword, VietnamRegion region, boolean regionalOnly) {
        String trimmed = keyword == null ? "" : keyword.strip();
        if (regionalOnly) {
            if (region == null) {
                return List.of();
            }
            Map<Long, List<RegionalVocabularyResponse>> byMaster = new LinkedHashMap<>();
            Map<Long, String> wordByMaster = new LinkedHashMap<>();
            for (RegionalVocabularyResponse variant :
                    regional.publishedInRegion(region, trimmed.isEmpty() ? null : trimmed)) {
                if (variant.region() != region) continue;
                byMaster.computeIfAbsent(variant.vocabularyId(), k -> new ArrayList<>()).add(variant);
                wordByMaster.putIfAbsent(variant.vocabularyId(), variant.masterWord());
            }

            Map<Long, VocabularyResponse> masterInfo = new LinkedHashMap<>();
            if (!trimmed.isEmpty()) {
                List<VocabularyResponse> masterMatches =
                        words.search(trimmed, VocabularyStatus.PUBLISHED, null);
                List<Long> additionalIds = new ArrayList<>();
                for (VocabularyResponse w : masterMatches) {
                    masterInfo.put(w.id(), w);
                    if (!byMaster.containsKey(w.id())) {
                        additionalIds.add(w.id());
                    }
                }
                List<Long> idsForAllVariants = new ArrayList<>(byMaster.keySet());
                idsForAllVariants.addAll(additionalIds);
                if (!idsForAllVariants.isEmpty()) {
                    Map<Long, List<RegionalVocabularyResponse>> refreshed =
                            groupByMasterForRegion(
                                    regional.forDestination(idsForAllVariants, region), region);
                    for (var entry : refreshed.entrySet()) {
                        byMaster.put(entry.getKey(), entry.getValue());
                        if (!entry.getValue().isEmpty()) {
                            wordByMaster.putIfAbsent(
                                    entry.getKey(), entry.getValue().getFirst().masterWord());
                        }
                    }
                }
            }

            List<Long> missingInfoIds =
                    byMaster.keySet().stream()
                            .filter(id -> !masterInfo.containsKey(id))
                            .toList();
            if (!missingInfoIds.isEmpty()) {
                for (VocabularyWord entity : words.findExistingWords(missingInfoIds)) {
                    if (entity.getStatus() == VocabularyStatus.PUBLISHED) {
                        masterInfo.put(entity.getId(), toMinimalResponse(entity));
                    }
                }
            }

            List<DestinationExploreContentResponse.Word> result = new ArrayList<>(byMaster.size());
            for (var entry : byMaster.entrySet()) {
                Long masterId = entry.getKey();
                VocabularyResponse info = masterInfo.get(masterId);
                String text = info != null ? info.word() : wordByMaster.get(masterId);
                String pronunciation = info != null ? info.pronunciation() : null;
                String status =
                        info != null && info.status() != null
                                ? info.status().name()
                                : VocabularyStatus.PUBLISHED.name();
                result.add(
                        new DestinationExploreContentResponse.Word(
                                masterId,
                                text,
                                pronunciation,
                                status,
                                List.copyOf(entry.getValue())));
            }
            return result;
        }

        List<VocabularyResponse> masterMatches =
                words.search(trimmed.isEmpty() ? null : trimmed, VocabularyStatus.PUBLISHED, null);
        Map<Long, VocabularyResponse> orderedMasters = new LinkedHashMap<>();
        for (VocabularyResponse w : masterMatches) {
            orderedMasters.put(w.id(), w);
        }

        Map<Long, List<RegionalVocabularyResponse>> variantsByMaster = Map.of();
        if (region != null) {
            if (!trimmed.isEmpty()) {
                List<Long> extraMasterIds = new ArrayList<>();
                for (RegionalVocabularyResponse variant :
                        regional.publishedInRegion(region, trimmed)) {
                    if (variant.region() == region
                            && !orderedMasters.containsKey(variant.vocabularyId())) {
                        extraMasterIds.add(variant.vocabularyId());
                    }
                }
                if (!extraMasterIds.isEmpty()) {
                    List<Long> uniqueExtras = new ArrayList<>(new LinkedHashSet<>(extraMasterIds));
                    for (VocabularyWord entity : words.findExistingWords(uniqueExtras)) {
                        if (entity.getStatus() == VocabularyStatus.PUBLISHED) {
                            orderedMasters.put(entity.getId(), toMinimalResponse(entity));
                        }
                    }
                }
            }
            if (!orderedMasters.isEmpty()) {
                variantsByMaster =
                        groupByMasterForRegion(
                                regional.forDestination(orderedMasters.keySet(), region), region);
            }
        }

        List<DestinationExploreContentResponse.Word> result =
                new ArrayList<>(orderedMasters.size());
        for (VocabularyResponse master : orderedMasters.values()) {
            result.add(
                    new DestinationExploreContentResponse.Word(
                            master.id(),
                            master.word(),
                            master.pronunciation(),
                            master.status() == null
                                    ? VocabularyStatus.PUBLISHED.name()
                                    : master.status().name(),
                            List.copyOf(variantsByMaster.getOrDefault(master.id(), List.of()))));
        }
        return result;
    }

    private static Map<Long, List<RegionalVocabularyResponse>> groupByMasterForRegion(
            List<RegionalVocabularyResponse> variants, VietnamRegion region) {
        if (variants == null || variants.isEmpty() || region == null) {
            return Map.of();
        }
        Map<Long, List<RegionalVocabularyResponse>> grouped = new LinkedHashMap<>();
        for (RegionalVocabularyResponse variant : variants) {
            if (variant.region() == region) {
                grouped.computeIfAbsent(variant.vocabularyId(), k -> new ArrayList<>())
                        .add(variant);
            }
        }
        return grouped;
    }

    private static VocabularyResponse toMinimalResponse(VocabularyWord entity) {
        return new VocabularyResponse(
                entity.getId(),
                entity.getWord(),
                entity.getPronunciation(),
                entity.getPartOfSpeech(),
                entity.getAudioUrl(),
                entity.getStatus(),
                entity.getPublishedAt(),
                entity.getArchivedAt(),
                List.of(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    /** Doc cac ID lien ket theo thu tu hien thi da luu. */
    private List<String> references(long id, String type) {
        return jdbc.queryForList(
                "SELECT target_id FROM destination_explore_references WHERE destination_id=? AND"
                        + " content_type=? ORDER BY display_order,target_id",
                String.class,
                id,
                type);
    }

    /** Thay nhom lien ket cua dia diem va luu dung thu tu request. */
    private void replace(long id, String type, List<String> ids) {
        jdbc.update(
                "DELETE FROM destination_explore_references WHERE destination_id=? AND"
                        + " content_type=?",
                id,
                type);
        for (int i = 0; i < ids.size(); i++)
            jdbc.update(
                    "INSERT INTO"
                        + " destination_explore_references(destination_id,content_type,target_id,display_order)"
                        + " VALUES(?,?,?,?)",
                    id,
                    type,
                    ids.get(i),
                    i);
    }

    /** Chan request chua ID lien ket bi trung. */
    private static void unique(List<?> values) {
        if (new HashSet<>(values).size() != values.size())
            throw new LearningException(
                    LearningException.Kind.INVALID, "Không được liên kết trùng nội dung.");
    }
}
