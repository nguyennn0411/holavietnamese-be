package com.sep490.backend.modules.vocabulary.service;

import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.vocabulary.dto.request.VocabularyRequest;
import com.sep490.backend.modules.vocabulary.dto.response.DictionaryMetadata;
import com.sep490.backend.modules.vocabulary.dto.response.VocabularyResponse;
import com.sep490.backend.modules.vocabulary.entity.VocabularyWord;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.mapper.VocabularyMapper;
import com.sep490.backend.modules.vocabulary.repository.VocabularyRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

/**
 * Nghiệp vụ quản trị kho từ vựng (vòng đời duyệt).
 */
@Service
@Transactional(readOnly = true)
public class VocabularyManagementService {

    private final VocabularyRepository repository;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    private final EntityManager entityManager;
    private final AuditLogPort auditLog;
    private final NotificationPort notifications;

    @Autowired
    public VocabularyManagementService(
            VocabularyRepository repository,
            org.springframework.jdbc.core.JdbcTemplate jdbc,
            EntityManager entityManager,
            AuditLogPort auditLog,
            NotificationPort notifications) {
        this.repository = repository;
        this.jdbc = jdbc;
        this.entityManager = entityManager;
        this.auditLog = auditLog;
        this.notifications = notifications;
    }

    public VocabularyManagementService(
            VocabularyRepository repository, org.springframework.jdbc.core.JdbcTemplate jdbc) {
        this(repository, jdbc, null, null, null);
    }

    /** Tim kiem theo cac bo loc va giu thu tu hien thi hien tai. */
    public List<VocabularyResponse> search(
            String keyword, VocabularyStatus status, String partOfSpeech) {
        return repository.search(keyword, status, partOfSpeech, true).stream()
                .map(VocabularyMapper::toResponse)
                .toList();
    }

    /** Lay chi tiet noi dung theo ID. */
    public VocabularyResponse findById(Long id) {
        return findWord(id);
    }

    /** Tao noi dung moi voi cac gia tri mac dinh hien tai. */
    @Transactional
    public VocabularyResponse create(VocabularyRequest request) {
        checkIdentity(request, -1L);

        VocabularyStatus status =
                request.status() == null ? VocabularyStatus.DRAFT : request.status();
        Instant now = Instant.now();

        VocabularyResponse word =
                new VocabularyResponse(
                        null,
                        VocabularyText.normalize(request.word()),
                        trimToNull(request.pronunciation()),
                        VocabularyPartOfSpeech.requireValid(request.partOfSpeech()),
                        normalizeLevel(request.cefrLevel()),
                        trimToNull(request.topic()),
                        trimToNull(request.audioUrl()),
                        status,
                        status == VocabularyStatus.PUBLISHED ? now : null,
                        status == VocabularyStatus.ARCHIVED ? now : null,
                        VocabularyMapper.mapMeanings(request.meanings()),
                        null,
                        null);

        return VocabularyMapper.toResponse(saveWord(word));
    }

    /** Tao ban nhap va chan viec tu gan trang thai xuat ban. */
    @Transactional
    public VocabularyResponse createDraft(VocabularyRequest request) {
        if (request.status() != null && request.status() != VocabularyStatus.DRAFT) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "Nội dung mới phải được lưu ở trạng thái DRAFT.");
        }
        return create(request);
    }

    /** Cap nhat noi dung sau khi kiem tra du lieu va trang thai hien tai. */
    @Transactional
    public VocabularyResponse update(Long id, VocabularyRequest request) {
        VocabularyResponse current = findWord(id);
        checkIdentity(request, id);

        VocabularyStatus status = request.status() == null ? current.status() : request.status();

        Instant publishedAt = current.publishedAt();
        Instant archivedAt = current.archivedAt();

        if (status == VocabularyStatus.PUBLISHED
                && current.status() != VocabularyStatus.PUBLISHED
                && publishedAt == null) {
            publishedAt = Instant.now();
        }

        if (status == VocabularyStatus.ARCHIVED
                && current.status() != VocabularyStatus.ARCHIVED
                && archivedAt == null) {
            archivedAt = Instant.now();
        }

        String resolvedPartOfSpeech =
                !VocabularyPartOfSpeech.isKnown(current.partOfSpeech())
                                && VocabularyPartOfSpeech.areEquivalent(
                                        current.partOfSpeech(), request.partOfSpeech())
                        ? current.partOfSpeech()
                        : VocabularyPartOfSpeech.requireValid(request.partOfSpeech());

        VocabularyResponse updated =
                new VocabularyResponse(
                        current.id(),
                        VocabularyText.normalize(request.word()),
                        trimToNull(request.pronunciation()),
                        resolvedPartOfSpeech,
                        normalizeLevel(request.cefrLevel()),
                        trimToNull(request.topic()),
                        trimToNull(request.audioUrl()),
                        status,
                        publishedAt,
                        archivedAt,
                        VocabularyMapper.mapMeanings(request.meanings()),
                        current.createdAt(),
                        current.updatedAt());

        saveWord(updated);
        var entity = repository.findById(id).orElseThrow();

        if (current.source() != null) {
            entity.setSourceMetadata(DictionaryMetadata.encode(current.source().markEdited()));
        }

        return VocabularyMapper.toResponse(repository.saveAndFlush(entity));
    }

    /** Chi cho phep chinh sua noi dung dang o trang thai ban nhap. */
    @Transactional
    public VocabularyResponse updateDraft(Long id, VocabularyRequest request) {
        var current = findWord(id);

        if (current.status() != VocabularyStatus.DRAFT) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT, "Chỉ nội dung DRAFT mới được chỉnh sửa.");
        }

        if (request.status() != null && request.status() != VocabularyStatus.DRAFT) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "Hãy dùng thao tác gửi duyệt thay vì thay đổi trạng thái trong biểu mẫu.");
        }

        return update(id, request);
    }

    /** Chuyen ban nhap sang cho duyet sau khi kiem tra trang thai. */
    @Transactional
    public VocabularyResponse submitReview(Long id) {
        return submitReview(id, null);
    }

    @Transactional
    public VocabularyResponse submitReview(Long id, LearnerPrincipal actor) {
        VocabularyWord entity = findLockedEntity(id);

        if (entity.getStatus() != VocabularyStatus.DRAFT) {
            throw invalidTransition(entity.getStatus(), VocabularyStatus.PENDING_REVIEW);
        }

        requireLearningMetadata(entity.getCefrLevel(), entity.getTopic());

        entity.setStatus(VocabularyStatus.PENDING_REVIEW);
        entity.setEditRequestStatus(null);
        entity.setEditRequestReason(null);
        entity.setEditRequestReviewNote(null);
        VocabularyWord saved = repository.saveAndFlush(entity);
        recordAudit(
                "SUBMIT_VOCABULARY",
                "/api/content/vocabulary/" + saved.getId(),
                "status=PENDING_REVIEW");
        notifyRole(
                "ADMIN",
                NotificationMessage.mandatory(
                                "Từ vựng mới đang chờ duyệt",
                                "Từ vựng \"" + saved.getWord() + "\" vừa được gửi để phê duyệt.",
                                NotificationType.CONTENT_REVIEW,
                                "/admin/vocabulary")
                        .withEnglish(
                                "Vocabulary awaiting review",
                                "The vocabulary entry \""
                                        + saved.getWord()
                                        + "\" was submitted for approval.")
                        .withEvent(NotificationEventCode.CONTENT_REVIEW_SUBMITTED));
        return VocabularyMapper.toResponse(saved);
    }

    /** Luu tru noi dung theo quy tac chuyen trang thai hien tai. */
    @Transactional
    public VocabularyResponse archive(Long id) {
        var current = findWord(id);

        if (current.status() == VocabularyStatus.PENDING_REVIEW) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT, "Nội dung đang chờ duyệt không thể lưu trữ.");
        }

        if (current.status() == VocabularyStatus.ARCHIVED) {
            return current;
        }

        return changeStatus(current, VocabularyStatus.ARCHIVED);
    }

    /** Khoi phuc noi dung da luu tru: ve PUBLISHED neu tung xuat ban, nguoc lai DRAFT. */
    @Transactional
    public VocabularyResponse restore(Long id) {
        var current = findWord(id);

        if (current.status() != VocabularyStatus.ARCHIVED) {
            throw invalidTransition(current.status(), VocabularyStatus.DRAFT);
        }

        VocabularyStatus target =
                current.publishedAt() != null
                        ? VocabularyStatus.PUBLISHED
                        : VocabularyStatus.DRAFT;
        return changeStatus(current, target);
    }

    /** Chuyen noi dung da xuat ban ve ban nhap de chinh sua (chi Admin). */
    @Transactional
    public VocabularyResponse revise(Long id) {
        var current = findWord(id);

        if (current.status() != VocabularyStatus.PUBLISHED) {
            throw invalidTransition(current.status(), VocabularyStatus.DRAFT);
        }

        return changeStatus(current, VocabularyStatus.DRAFT);
    }

    /** Content Creator gui yeu cau mo chinh sua tu vung da xuat ban. Tu van giu PUBLISHED. */
    @Transactional
    public VocabularyResponse requestEdit(Long id, String reason, LearnerPrincipal actor) {
        String cleanReason = trimToNull(reason);
        if (cleanReason == null) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Vui lòng nhập lý do cần chỉnh sửa từ vựng.");
        }
        if (cleanReason.length() > 2000) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Lý do chỉnh sửa tối đa 2000 ký tự.");
        }

        VocabularyWord entity = findLockedEntity(id);
        if (entity.getStatus() != VocabularyStatus.PUBLISHED) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ từ vựng đã xuất bản mới cần gửi yêu cầu mở chỉnh sửa.");
        }
        if ("PENDING".equals(entity.getEditRequestStatus())) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Yêu cầu mở chỉnh sửa của từ vựng này đang chờ Admin duyệt.");
        }

        entity.setEditRequestStatus("PENDING");
        entity.setEditRequestReason(cleanReason);
        entity.setEditRequestedBy(actor != null ? actor.id() : null);
        entity.setEditRequestedAt(Instant.now());
        entity.setEditRequestReviewedBy(null);
        entity.setEditRequestReviewNote(null);
        entity.setEditRequestReviewedAt(null);
        VocabularyWord saved = repository.saveAndFlush(entity);

        recordAudit(
                "REQUEST_EDIT_VOCABULARY",
                "/api/content/vocabulary/" + saved.getId(),
                "reason=" + cleanReason);
        notifyRole(
                "ADMIN",
                NotificationMessage.mandatory(
                                "Yêu cầu chỉnh sửa từ vựng đã xuất bản",
                                "Content Creator yêu cầu mở chỉnh sửa từ vựng \""
                                        + saved.getWord()
                                        + "\". Lý do: "
                                        + cleanReason,
                                NotificationType.CONTENT_REVIEW,
                                "/admin/vocabulary")
                        .withEnglish(
                                "Edit request for a published vocabulary entry",
                                "A Content Creator asked to edit \""
                                        + saved.getWord()
                                        + "\". Reason: "
                                        + cleanReason)
                        .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_REQUEST));
        return VocabularyMapper.toResponse(saved);
    }

    /** Admin duyet (chuyen ve DRAFT) hoac tu choi (giu PUBLISHED, bat buoc ghi chu) yeu cau sua. */
    @Transactional
    public VocabularyResponse reviewEditRequest(
            Long id, String decision, String note, LearnerPrincipal actor) {
        VocabularyWord entity = findLockedEntity(id);
        if (entity.getStatus() != VocabularyStatus.PUBLISHED) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Từ vựng này không còn ở trạng thái đã xuất bản.");
        }
        if (!"PENDING".equals(entity.getEditRequestStatus())) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Không có yêu cầu mở chỉnh sửa nào đang chờ duyệt cho từ vựng này.");
        }

        String normalized = decision != null ? decision.trim().toUpperCase(Locale.ROOT) : "";
        String cleanNote = trimToNull(note);
        if (cleanNote != null && cleanNote.length() > 2000) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Phản hồi tối đa 2000 ký tự.");
        }

        boolean approved;
        if ("APPROVE".equals(normalized)) {
            entity.setEditRequestStatus("APPROVED");
            entity.setStatus(VocabularyStatus.DRAFT);
            approved = true;
        } else if ("REJECT".equals(normalized)) {
            if (cleanNote == null) {
                throw new LearningException(
                        LearningException.Kind.INVALID,
                        "Vui lòng nhập phản hồi khi từ chối yêu cầu chỉnh sửa.");
            }
            entity.setEditRequestStatus("REJECTED");
            approved = false;
        } else {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Quyết định phải là APPROVE hoặc REJECT.");
        }

        entity.setEditRequestReviewedBy(actor != null ? actor.id() : null);
        entity.setEditRequestReviewNote(cleanNote);
        entity.setEditRequestReviewedAt(Instant.now());
        VocabularyWord saved = repository.saveAndFlush(entity);

        recordAudit(
                approved ? "APPROVE_VOCABULARY_EDIT_REQUEST" : "REJECT_VOCABULARY_EDIT_REQUEST",
                "/api/admin/vocabulary/" + saved.getId(),
                "status=" + saved.getStatus());
        if (saved.getEditRequestedBy() != null) {
            notifyUser(
                    saved.getEditRequestedBy(),
                    NotificationMessage.mandatory(
                                    approved
                                            ? "Đã mở quyền chỉnh sửa từ vựng"
                                            : "Yêu cầu chỉnh sửa từ vựng bị từ chối",
                                    approved
                                            ? "Yêu cầu chỉnh sửa từ vựng \""
                                                    + saved.getWord()
                                                    + "\" đã được duyệt. Từ vựng đã chuyển về Bản nháp để bạn chỉnh sửa và gửi duyệt lại."
                                            : "Yêu cầu chỉnh sửa từ vựng \""
                                                    + saved.getWord()
                                                    + "\" đã bị từ chối. Phản hồi: "
                                                    + cleanNote,
                                    NotificationType.CONTENT_REVIEW,
                                    "/content/vocabulary")
                            .withEnglish(
                                    approved
                                            ? "Vocabulary editing unlocked"
                                            : "Vocabulary edit request rejected",
                                    approved
                                            ? "Your edit request for \""
                                                    + saved.getWord()
                                                    + "\" was approved. The entry is back in Draft for editing and resubmission."
                                            : "Your edit request for \""
                                                    + saved.getWord()
                                                    + "\" was rejected. Feedback: "
                                                    + cleanNote)
                            .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_DECISION));
        }
        return VocabularyMapper.toResponse(saved);
    }

    /** Phe duyet hoac tra noi dung ve ban nhap theo quyet dinh kiem duyet. */
    @Transactional
    public VocabularyResponse review(Long id, ContentReviewRequest.Decision decision) {
        return review(id, decision, null);
    }

    @Transactional
    public VocabularyResponse review(
            Long id, ContentReviewRequest.Decision decision, LearnerPrincipal actor) {
        VocabularyWord entity = findLockedEntity(id);

        if (entity.getStatus() != VocabularyStatus.PENDING_REVIEW) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ nội dung PENDING_REVIEW mới có thể được duyệt.");
        }

        boolean approved = decision == ContentReviewRequest.Decision.APPROVE;
        if (approved) {
            requireLearningMetadata(entity.getCefrLevel(), entity.getTopic());
            entity.setStatus(VocabularyStatus.PUBLISHED);
            entity.setPublishedAt(Instant.now());
        } else {
            entity.setStatus(VocabularyStatus.DRAFT);
        }
        VocabularyWord saved = repository.saveAndFlush(entity);
        recordAudit(
                approved ? "APPROVE_VOCABULARY" : "REJECT_VOCABULARY",
                "/api/admin/vocabulary/" + saved.getId(),
                "status=" + saved.getStatus());
        if (saved.getEditRequestedBy() != null) {
            notifyUser(
                    saved.getEditRequestedBy(),
                    NotificationMessage.mandatory(
                                    approved
                                            ? "Từ vựng đã được phê duyệt"
                                            : "Từ vựng cần chỉnh sửa thêm",
                                    approved
                                            ? "Từ vựng \""
                                                    + saved.getWord()
                                                    + "\" đã được phê duyệt và xuất bản."
                                            : "Từ vựng \""
                                                    + saved.getWord()
                                                    + "\" đã được trả về Bản nháp để chỉnh sửa.",
                                    NotificationType.CONTENT_REVIEW,
                                    "/content/vocabulary")
                            .withEnglish(
                                    approved ? "Vocabulary approved" : "Vocabulary returned to draft",
                                    approved
                                            ? "The vocabulary entry \""
                                                    + saved.getWord()
                                                    + "\" was approved and published."
                                            : "The vocabulary entry \""
                                                    + saved.getWord()
                                                    + "\" was returned to Draft for revision.")
                            .withEvent(NotificationEventCode.CONTENT_REVIEW_DECISION));
        }
        return VocabularyMapper.toResponse(saved);
    }

    /** Phe duyet cac noi dung dang cho duyet trong cung mot thao tac. */
    @Transactional
    public int approveAllPending() {
        return repository.approveAllPending(
                VocabularyStatus.PENDING_REVIEW, VocabularyStatus.PUBLISHED, Instant.now());
    }

    /** Gui toan bo ban nhap co du trinh do va chu de sang cho Admin duyet. */
    @Transactional
    public int submitAllDrafts() {
        return repository.submitAllDrafts(
                VocabularyStatus.DRAFT, VocabularyStatus.PENDING_REVIEW, Instant.now());
    }

    /** Doi trang thai va thoi diem xuat ban hoac luu tru theo quy tac cu. */
    private VocabularyResponse changeStatus(VocabularyResponse current, VocabularyStatus status) {
        var now = Instant.now();

        var changed =
                new VocabularyResponse(
                        current.id(),
                        current.word(),
                        current.pronunciation(),
                        current.partOfSpeech(),
                        current.cefrLevel(),
                        current.topic(),
                        current.audioUrl(),
                        status,
                        status == VocabularyStatus.PUBLISHED ? now : current.publishedAt(),
                        status == VocabularyStatus.ARCHIVED ? now : current.archivedAt(),
                        current.meanings(),
                        current.createdAt(),
                        current.updatedAt());

        return VocabularyMapper.toResponse(saveWord(changed));
    }

    /** Tao loi cho thao tac chuyen trang thai khong hop le. */
    private static LearningException invalidTransition(VocabularyStatus from, VocabularyStatus to) {
        return new LearningException(
                LearningException.Kind.CONFLICT,
                "Không thể chuyển trạng thái từ " + from + " sang " + to + ".");
    }

    /** Tim tu vung va tra loi khong tim thay neu ID khong ton tai. */
    private VocabularyResponse findWord(Long id) {
        return repository
                .findById(id)
                .map(VocabularyMapper::toResponse)
                .orElseThrow(() -> LearningException.notFound("Vocabulary"));
    }

    private VocabularyWord findLockedEntity(Long id) {
        if (entityManager == null) {
            return repository
                    .findById(id)
                    .orElseThrow(() -> LearningException.notFound("Vocabulary"));
        }
        VocabularyWord entity =
                entityManager.find(VocabularyWord.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (entity == null) {
            throw LearningException.notFound("Vocabulary");
        }
        return entity;
    }

    private void recordAudit(String action, String path, String detail) {
        if (auditLog != null) auditLog.record(action, path, detail, null);
    }

    private void notifyRole(String role, NotificationMessage message) {
        if (notifications != null) notifications.sendToRole(role, message);
    }

    private void notifyUser(Long userId, NotificationMessage message) {
        if (notifications != null && userId != null) notifications.send(userId, message);
    }

    /** Chuan hoa gia tri tuy chon, giu quy uoc null cua du lieu cu. */
    private static String trimToNull(String value) {
        if (value == null) return null;

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String normalizeLevel(String value) {
        String level = trimToNull(value);
        return level == null ? null : level.toUpperCase(java.util.Locale.ROOT);
    }

    private static void requireLearningMetadata(String level, String topic) {
        if (trimToNull(level) == null || trimToNull(topic) == null) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "Cần chọn trình độ CEFR và chủ đề trước khi gửi duyệt hoặc xuất bản từ vựng.");
        }
    }

    /** Khoa module va kiem tra trung tu, tu loai, bao toan dau tieng Viet. */
    private void checkIdentity(VocabularyRequest request, Long id) {
        jdbc.queryForObject(
                "SELECT module FROM content_import_locks WHERE module='VOCABULARY' FOR UPDATE",
                String.class);

        String normalizedWord = VocabularyText.normalize(request.word());
        // Kiem tra dau tieng Viet sau khi database loc theo collation va cac tu loai tuong duong.
        boolean duplicate =
                VocabularyPartOfSpeech.equivalentValues(request.partOfSpeech()).stream()
                        .flatMap(
                                variant ->
                                        repository
                                                .findByWordIgnoreCaseAndPartOfSpeechIgnoreCase(
                                                        normalizedWord, variant)
                                                .stream())
                        .anyMatch(
                                word ->
                                        !word.getId().equals(id)
                                                && VocabularyText.normalize(word.getWord())
                                                        .equalsIgnoreCase(normalizedWord)
                                                && VocabularyPartOfSpeech.areEquivalent(
                                                        word.getPartOfSpeech(),
                                                        request.partOfSpeech()));
        if (duplicate) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Từ và từ loại đã tồn tại. Hãy sửa mục từ hiện có để thêm nghĩa.");
        }
    }

    /** Luu entity va danh dau nguon tu dien da duoc chinh sua. */
    private VocabularyWord saveWord(VocabularyResponse word) {
        var entity =
                word.id() == null
                        ? new VocabularyWord()
                        : repository.findById(word.id()).orElseThrow();
        if (word.id() != null
                && entity.getSourceMetadata() != null
                && !entity.getSourceMetadata().isBlank()) {
            var source =
                    DictionaryMetadata.decode(
                            entity.getSourceMetadata(), DictionaryMetadata.Source.class);
            entity.setSourceMetadata(DictionaryMetadata.encode(source.markEdited()));
        }
        VocabularyMapper.updateEntity(entity, word);
        return repository.saveAndFlush(entity);
    }

    /** Truy van du lieu theo bo loc va gioi han kich thuoc trang. */
    public org.springframework.data.domain.Page<VocabularyResponse> searchPage(
            String keyword,
            VocabularyStatus status,
            String part,
            int page,
            int size,
            boolean exact) {

        if (keyword != null && keyword.length() > 200) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Từ khóa tối đa 200 ký tự.");
        }

        return repository
                .searchPage(keyword, status, part, page, size, exact, true)
                .map(VocabularyMapper::toResponse);
    }

    /** Tìm kiếm có phân trang. */
    public org.springframework.data.domain.Page<VocabularyResponse> searchPage(
            String keyword,
            VocabularyStatus status,
            String part,
            String level,
            String topic,
            int page,
            int size,
            boolean exact) {
        return searchPage(keyword, status, null, part, level, topic, page, size, exact);
    }

    public org.springframework.data.domain.Page<VocabularyResponse> searchPage(
            String keyword,
            VocabularyStatus status,
            String editRequestStatus,
            String part,
            String level,
            String topic,
            int page,
            int size,
            boolean exact) {
        return repository
                .searchPage(
                        keyword,
                        status,
                        editRequestStatus,
                        part,
                        level,
                        topic,
                        page,
                        size,
                        exact,
                        true)
                .map(VocabularyMapper::toResponse);
    }

    /** Lay tu chuan theo ID de module khac kiem tra lien ket. */
    public java.util.Optional<VocabularyWord> findExistingWord(Long id) {
        return repository.findById(id);
    }

    /** Lay cac tu chuan duoc chon khi quan ly lien ket noi dung. */
    public List<VocabularyWord> findExistingWords(List<Long> ids) {
        return repository.findAllById(ids);
    }
}
