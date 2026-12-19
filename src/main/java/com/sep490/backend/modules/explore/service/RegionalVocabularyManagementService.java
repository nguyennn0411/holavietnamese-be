package com.sep490.backend.modules.explore.service;

import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.explore.dto.request.RegionalVocabularyRequest;
import com.sep490.backend.modules.explore.dto.response.RegionalVocabularyResponse;
import com.sep490.backend.modules.explore.entity.RegionalVocabulary;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.mapper.RegionalVocabularyMapper;
import com.sep490.backend.modules.explore.repository.RegionalVocabularyRepository;
import com.sep490.backend.modules.vocabulary.entity.enums.VocabularyStatus;
import com.sep490.backend.modules.vocabulary.service.VocabularyManagementService;
import com.sep490.backend.modules.vocabulary.service.VocabularyText;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.criteria.Predicate;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Nghiệp vụ quản trị từ vựng vùng miền (vòng đời duyệt).
 */
@Service
@Transactional(readOnly = true)
public class RegionalVocabularyManagementService {
    private final RegionalVocabularyRepository repository;
    private final VocabularyManagementService vocabulary;
    private final EntityManager entityManager;
    private final AuditLogPort auditLog;
    private final NotificationPort notifications;

    @Autowired
    public RegionalVocabularyManagementService(
            RegionalVocabularyRepository repository,
            VocabularyManagementService vocabulary,
            EntityManager entityManager,
            AuditLogPort auditLog,
            NotificationPort notifications) {
        this.repository = repository;
        this.vocabulary = vocabulary;
        this.entityManager = entityManager;
        this.auditLog = auditLog;
        this.notifications = notifications;
    }

    public RegionalVocabularyManagementService(
            RegionalVocabularyRepository repository, VocabularyManagementService vocabulary) {
        this(repository, vocabulary, null, null, null);
    }

    /** Tim kiem theo cac bo loc va giu thu tu hien thi hien tai. */
    private List<RegionalVocabularyResponse> search(
            String keyword,
            VietnamRegion region,
            Long vocabularyId,
            Collection<Long> vocabularyIds,
            VocabularyStatus status,
            boolean publishedOnly) {
        return repository
                .findAll(
                        specification(
                                keyword,
                                region,
                                vocabularyId,
                                vocabularyIds,
                                status,
                                publishedOnly),
                        Sort.by("vocabulary.word", "vocabulary.id", "region", "word", "id"))
                .stream()
                .map(RegionalVocabularyMapper::toResponse)
                .toList();
    }

    /** Truy van du lieu theo bo loc va gioi han kich thuoc trang. */
    public Page<RegionalVocabularyResponse> searchPage(
            String keyword,
            VietnamRegion region,
            Long vocabularyId,
            VocabularyStatus status,
            int page,
            int size) {
        return searchPage(keyword, region, vocabularyId, status, null, page, size);
    }

    public Page<RegionalVocabularyResponse> searchPage(
            String keyword,
            VietnamRegion region,
            Long vocabularyId,
            VocabularyStatus status,
            String editRequestStatus,
            int page,
            int size) {
        var pageable =
                PageRequest.of(
                        Math.max(0, page),
                        Math.max(1, Math.min(size, 100)),
                        Sort.by("vocabulary.word", "vocabulary.id", "region", "word", "id"));
        return repository
                .findAll(
                        specification(
                                keyword,
                                region,
                                vocabularyId,
                                null,
                                status,
                                editRequestStatus,
                                false),
                        pageable)
                .map(RegionalVocabularyMapper::toResponse);
    }

    /** Tao dieu kien truy van theo cac bo loc ma van giu thu tu sap xep cu. */
    private Specification<RegionalVocabulary> specification(
            String keyword,
            VietnamRegion region,
            Long vocabularyId,
            Collection<Long> vocabularyIds,
            VocabularyStatus status,
            boolean publishedOnly) {
        return specification(
                keyword, region, vocabularyId, vocabularyIds, status, null, publishedOnly);
    }

    private Specification<RegionalVocabulary> specification(
            String keyword,
            VietnamRegion region,
            Long vocabularyId,
            Collection<Long> vocabularyIds,
            VocabularyStatus status,
            String editRequestStatus,
            boolean publishedOnly) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            var master = root.join("vocabulary");
            if (publishedOnly) {
                predicates.add(cb.equal(root.get("status"), VocabularyStatus.PUBLISHED));
                predicates.add(cb.equal(master.get("status"), VocabularyStatus.PUBLISHED));
            } else if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (editRequestStatus != null && !editRequestStatus.isBlank()) {
                predicates.add(
                        cb.equal(
                                root.get("editRequestStatus"),
                                editRequestStatus.strip().toUpperCase(Locale.ROOT)));
            }
            if (region != null) predicates.add(cb.equal(root.get("region"), region));
            if (vocabularyId != null) predicates.add(cb.equal(master.get("id"), vocabularyId));
            if (vocabularyIds != null && !vocabularyIds.isEmpty()) {
                predicates.add(master.get("id").in(vocabularyIds));
            }
            if (keyword != null && !keyword.isBlank()) {
                var text = keyword.strip().toLowerCase(Locale.ROOT);
                predicates.add(
                        cb.or(
                                cb.gt(cb.locate(cb.lower(root.get("word")), text), 0),
                                cb.gt(cb.locate(cb.lower(root.get("meaning")), text), 0),
                                cb.gt(cb.locate(cb.lower(master.get("word")), text), 0)));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    /** Lay chi tiet theo ID va quyen truy cap hien tai. */
    public RegionalVocabularyResponse get(long id) {
        return RegionalVocabularyMapper.toResponse(find(id));
    }

    /** Lay cac bien the thuoc vung va cac tu chuan da gan vao dia diem. */
    public List<RegionalVocabularyResponse> forDestination(
            Collection<Long> masterIds, VietnamRegion region, boolean publishedOnly) {
        if (masterIds.isEmpty()) return List.of();
        return search(null, region, null, masterIds, null, publishedOnly);
    }

    /** Tao noi dung moi voi cac gia tri mac dinh hien tai. */
    @Transactional
    public RegionalVocabularyResponse create(RegionalVocabularyRequest request) {
        return save(new RegionalVocabulary(), request);
    }

    /** Cap nhat noi dung sau khi kiem tra du lieu va trang thai hien tai. */
    @Transactional
    public RegionalVocabularyResponse update(long id, RegionalVocabularyRequest request) {
        return save(find(id), request);
    }

    /** Tao ban nhap va chan viec tu gan trang thai xuat ban. */
    @Transactional
    public RegionalVocabularyResponse createDraft(RegionalVocabularyRequest request) {
        if (request.status() != null && request.status() != VocabularyStatus.DRAFT)
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "Nội dung mới phải được lưu ở trạng thái DRAFT.");
        return create(request);
    }

    /** Chi cho phep chinh sua noi dung dang o trang thai ban nhap. */
    @Transactional
    public RegionalVocabularyResponse updateDraft(long id, RegionalVocabularyRequest request) {
        var row = find(id);
        if (row.getStatus() != VocabularyStatus.DRAFT)
            throw new LearningException(
                    LearningException.Kind.CONFLICT, "Chỉ nội dung DRAFT mới được chỉnh sửa.");
        if (request.status() != null && request.status() != VocabularyStatus.DRAFT)
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "Hãy dùng thao tác gửi duyệt thay vì thay đổi trạng thái trong biểu mẫu.");
        return save(row, request);
    }

    /** Chuyen ban nhap sang cho duyet sau khi kiem tra trang thai. */
    @Transactional
    public RegionalVocabularyResponse submitReview(long id) {
        return submitReview(id, null);
    }

    @Transactional
    public RegionalVocabularyResponse submitReview(long id, LearnerPrincipal actor) {
        var row = findLocked(id);
        if (row.getStatus() != VocabularyStatus.DRAFT)
            throw new LearningException(
                    LearningException.Kind.CONFLICT, "Chỉ nội dung DRAFT mới có thể gửi duyệt.");
        row.setStatus(VocabularyStatus.PENDING_REVIEW);
        row.setEditRequestStatus(null);
        row.setEditRequestReason(null);
        row.setEditRequestReviewNote(null);
        RegionalVocabulary saved = repository.saveAndFlush(row);
        recordAudit(
                "SUBMIT_REGIONAL_VOCABULARY",
                "/api/content/regional-language/" + saved.getId(),
                "status=PENDING_REVIEW");
        notifyRole(
                "ADMIN",
                NotificationMessage.mandatory(
                                "Từ vựng vùng miền mới đang chờ duyệt",
                                "Biến thể vùng miền \""
                                        + saved.getWord()
                                        + "\" vừa được gửi để phê duyệt.",
                                NotificationType.CONTENT_REVIEW,
                                "/admin/regional-language")
                        .withEnglish(
                                "Regional vocabulary awaiting review",
                                "The regional variant \""
                                        + saved.getWord()
                                        + "\" was submitted for approval.")
                        .withEvent(NotificationEventCode.CONTENT_REVIEW_SUBMITTED));
        return RegionalVocabularyMapper.toResponse(saved);
    }

    /** Luu tru noi dung theo quy tac chuyen trang thai hien tai. */
    @Transactional
    public RegionalVocabularyResponse archive(long id) {
        var row = find(id);
        if (row.getStatus() == VocabularyStatus.PENDING_REVIEW)
            throw new LearningException(
                    LearningException.Kind.CONFLICT, "Nội dung đang chờ duyệt không thể lưu trữ.");
        row.setStatus(VocabularyStatus.ARCHIVED);
        return RegionalVocabularyMapper.toResponse(repository.saveAndFlush(row));
    }

    /** Khoi phuc noi dung da luu tru: ve PUBLISHED neu tung xuat ban, nguoc lai DRAFT. */
    @Transactional
    public RegionalVocabularyResponse restore(long id) {
        var row = find(id);
        if (row.getStatus() != VocabularyStatus.ARCHIVED)
            throw new LearningException(
                    LearningException.Kind.CONFLICT, "Chỉ nội dung ARCHIVED mới có thể khôi phục.");
        row.setStatus(
                row.getPublishedAt() != null
                        ? VocabularyStatus.PUBLISHED
                        : VocabularyStatus.DRAFT);
        return RegionalVocabularyMapper.toResponse(repository.saveAndFlush(row));
    }

    /** Chuyen noi dung da xuat ban ve ban nhap de chinh sua (chi Admin). */
    @Transactional
    public RegionalVocabularyResponse revise(long id) {
        var row = find(id);
        if (row.getStatus() != VocabularyStatus.PUBLISHED)
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ nội dung PUBLISHED mới có thể chuyển về bản nháp để sửa.");
        row.setStatus(VocabularyStatus.DRAFT);
        return RegionalVocabularyMapper.toResponse(repository.saveAndFlush(row));
    }

    /** Content Creator gui yeu cau mo chinh sua bien the vung mien da xuat ban. */
    @Transactional
    public RegionalVocabularyResponse requestEdit(long id, String reason, LearnerPrincipal actor) {
        String cleanReason = optional(reason);
        if (cleanReason == null) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "Vui lòng nhập lý do cần chỉnh sửa từ vựng vùng miền.");
        }
        if (cleanReason.length() > 2000) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Lý do chỉnh sửa tối đa 2000 ký tự.");
        }

        RegionalVocabulary row = findLocked(id);
        if (row.getStatus() != VocabularyStatus.PUBLISHED) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ từ vựng vùng miền đã xuất bản mới cần gửi yêu cầu mở chỉnh sửa.");
        }
        if ("PENDING".equals(row.getEditRequestStatus())) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Yêu cầu mở chỉnh sửa của biến thể này đang chờ Admin duyệt.");
        }

        row.setEditRequestStatus("PENDING");
        row.setEditRequestReason(cleanReason);
        row.setEditRequestedBy(actor != null ? actor.id() : null);
        row.setEditRequestedAt(Instant.now());
        row.setEditRequestReviewedBy(null);
        row.setEditRequestReviewNote(null);
        row.setEditRequestReviewedAt(null);
        RegionalVocabulary saved = repository.saveAndFlush(row);

        recordAudit(
                "REQUEST_EDIT_REGIONAL_VOCABULARY",
                "/api/content/regional-language/" + saved.getId(),
                "reason=" + cleanReason);
        notifyRole(
                "ADMIN",
                NotificationMessage.mandatory(
                                "Yêu cầu chỉnh sửa từ vựng vùng miền đã xuất bản",
                                "Content Creator yêu cầu mở chỉnh sửa biến thể \""
                                        + saved.getWord()
                                        + "\". Lý do: "
                                        + cleanReason,
                                NotificationType.CONTENT_REVIEW,
                                "/admin/regional-language")
                        .withEnglish(
                                "Edit request for a published regional variant",
                                "A Content Creator asked to edit \""
                                        + saved.getWord()
                                        + "\". Reason: "
                                        + cleanReason)
                        .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_REQUEST));
        return RegionalVocabularyMapper.toResponse(saved);
    }

    /** Admin duyet (chuyen ve DRAFT) hoac tu choi (giu PUBLISHED, bat buoc ghi chu) yeu cau sua. */
    @Transactional
    public RegionalVocabularyResponse reviewEditRequest(
            long id, String decision, String note, LearnerPrincipal actor) {
        RegionalVocabulary row = findLocked(id);
        if (row.getStatus() != VocabularyStatus.PUBLISHED) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Biến thể này không còn ở trạng thái đã xuất bản.");
        }
        if (!"PENDING".equals(row.getEditRequestStatus())) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Không có yêu cầu mở chỉnh sửa nào đang chờ duyệt cho biến thể này.");
        }

        String normalized = decision != null ? decision.trim().toUpperCase(Locale.ROOT) : "";
        String cleanNote = optional(note);
        if (cleanNote != null && cleanNote.length() > 2000) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Phản hồi tối đa 2000 ký tự.");
        }

        boolean approved;
        if ("APPROVE".equals(normalized)) {
            row.setEditRequestStatus("APPROVED");
            row.setStatus(VocabularyStatus.DRAFT);
            approved = true;
        } else if ("REJECT".equals(normalized)) {
            if (cleanNote == null) {
                throw new LearningException(
                        LearningException.Kind.INVALID,
                        "Vui lòng nhập phản hồi khi từ chối yêu cầu chỉnh sửa.");
            }
            row.setEditRequestStatus("REJECTED");
            approved = false;
        } else {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Quyết định phải là APPROVE hoặc REJECT.");
        }

        row.setEditRequestReviewedBy(actor != null ? actor.id() : null);
        row.setEditRequestReviewNote(cleanNote);
        row.setEditRequestReviewedAt(Instant.now());
        RegionalVocabulary saved = repository.saveAndFlush(row);

        recordAudit(
                approved
                        ? "APPROVE_REGIONAL_VOCABULARY_EDIT_REQUEST"
                        : "REJECT_REGIONAL_VOCABULARY_EDIT_REQUEST",
                "/api/admin/regional-language/" + saved.getId(),
                "status=" + saved.getStatus());
        if (saved.getEditRequestedBy() != null) {
            notifyUser(
                    saved.getEditRequestedBy(),
                    NotificationMessage.mandatory(
                                    approved
                                            ? "Đã mở quyền chỉnh sửa từ vựng vùng miền"
                                            : "Yêu cầu chỉnh sửa từ vựng vùng miền bị từ chối",
                                    approved
                                            ? "Yêu cầu chỉnh sửa biến thể \""
                                                    + saved.getWord()
                                                    + "\" đã được duyệt. Biến thể đã chuyển về Bản nháp để bạn chỉnh sửa và gửi duyệt lại."
                                            : "Yêu cầu chỉnh sửa biến thể \""
                                                    + saved.getWord()
                                                    + "\" đã bị từ chối. Phản hồi: "
                                                    + cleanNote,
                                    NotificationType.CONTENT_REVIEW,
                                    "/content/regional-language")
                            .withEnglish(
                                    approved
                                            ? "Regional vocabulary editing unlocked"
                                            : "Regional vocabulary edit request rejected",
                                    approved
                                            ? "Your edit request for \""
                                                    + saved.getWord()
                                                    + "\" was approved. The variant is back in Draft for editing and resubmission."
                                            : "Your edit request for \""
                                                    + saved.getWord()
                                                    + "\" was rejected. Feedback: "
                                                    + cleanNote)
                            .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_DECISION));
        }
        return RegionalVocabularyMapper.toResponse(saved);
    }

    /** Phe duyet hoac tra noi dung ve ban nhap theo quyet dinh kiem duyet. */
    @Transactional
    public RegionalVocabularyResponse review(long id, ContentReviewRequest.Decision decision) {
        return review(id, decision, null);
    }

    @Transactional
    public RegionalVocabularyResponse review(
            long id, ContentReviewRequest.Decision decision, LearnerPrincipal actor) {
        var row = findLocked(id);
        if (row.getStatus() != VocabularyStatus.PENDING_REVIEW)
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ nội dung PENDING_REVIEW mới có thể được duyệt.");
        boolean approved = decision == ContentReviewRequest.Decision.APPROVE;
        if (approved) {
            row.setStatus(VocabularyStatus.PUBLISHED);
            row.setPublishedAt(Instant.now());
        } else {
            row.setStatus(VocabularyStatus.DRAFT);
        }
        RegionalVocabulary saved = repository.saveAndFlush(row);
        recordAudit(
                approved ? "APPROVE_REGIONAL_VOCABULARY" : "REJECT_REGIONAL_VOCABULARY",
                "/api/admin/regional-language/" + saved.getId(),
                "status=" + saved.getStatus());
        if (saved.getEditRequestedBy() != null) {
            notifyUser(
                    saved.getEditRequestedBy(),
                    NotificationMessage.mandatory(
                                    approved
                                            ? "Từ vựng vùng miền đã được phê duyệt"
                                            : "Từ vựng vùng miền cần chỉnh sửa thêm",
                                    approved
                                            ? "Biến thể \""
                                                    + saved.getWord()
                                                    + "\" đã được phê duyệt và xuất bản."
                                            : "Biến thể \""
                                                    + saved.getWord()
                                                    + "\" đã được trả về Bản nháp để chỉnh sửa.",
                                    NotificationType.CONTENT_REVIEW,
                                    "/content/regional-language")
                            .withEnglish(
                                    approved
                                            ? "Regional variant approved"
                                            : "Regional variant returned to draft",
                                    approved
                                            ? "The regional variant \""
                                                    + saved.getWord()
                                                    + "\" was approved and published."
                                            : "The regional variant \""
                                                    + saved.getWord()
                                                    + "\" was returned to Draft for revision.")
                            .withEvent(NotificationEventCode.CONTENT_REVIEW_DECISION));
        }
        return RegionalVocabularyMapper.toResponse(saved);
    }

    private RegionalVocabulary findLocked(long id) {
        if (entityManager == null) return find(id);
        RegionalVocabulary row =
                entityManager.find(RegionalVocabulary.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (row == null) throw LearningException.notFound("Regional vocabulary");
        return row;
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

    /** Phe duyet cac noi dung dang cho duyet trong cung mot thao tac. */
    @Transactional
    public int approveAllPending() {
        return repository.approveAllPending(
                VocabularyStatus.PENDING_REVIEW, VocabularyStatus.PUBLISHED, Instant.now());
    }

    /** Gui tat ca bien the ban nhap sang cho Admin duyet. */
    @Transactional
    public int submitAllDrafts() {
        return repository.submitAllDrafts(
                VocabularyStatus.DRAFT, VocabularyStatus.PENDING_REVIEW, Instant.now());
    }

    /** Kiem tra va luu cac lien ket theo dung thu tu trong request. */
    private RegionalVocabularyResponse save(
            RegionalVocabulary row, RegionalVocabularyRequest input) {
        var master =
                vocabulary
                        .findExistingWord(input.vocabularyId())
                        .orElseThrow(() -> LearningException.notFound("Master vocabulary"));
        var word = input.word().strip();
        long excludedId = row.getId() == null ? -1L : row.getId();
        String normalizedWord = VocabularyText.normalize(word);
        if (repository.findByVocabularyIdAndRegion(master.getId(), input.region()).stream()
                .anyMatch(
                        existing ->
                                existing.getId() != excludedId
                                        && VocabularyText.normalize(existing.getWord())
                                                .equalsIgnoreCase(normalizedWord)))
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Biến thể này đã tồn tại cho từ chuẩn và vùng đã chọn.");
        row.setVocabulary(master);
        row.setRegion(input.region());
        row.setWord(word);
        row.setMeaning(input.meaning().strip());
        row.setMeaningEn(optional(input.meaningEn()));
        row.setPronunciation(optional(input.pronunciation()));
        row.setAudioUrl(optional(input.audioUrl()));
        row.setExampleSentence(optional(input.exampleSentence()));
        row.setExampleSentenceEn(optional(input.exampleSentenceEn()));
        row.setUsageNote(optional(input.usageNote()));
        row.setUsageNoteEn(optional(input.usageNoteEn()));
        if (input.status() != null) row.setStatus(input.status());
        return RegionalVocabularyMapper.toResponse(repository.saveAndFlush(row));
    }

    /** Tim bien the vung mien theo ID, bao loi neu khong ton tai. */
    private RegionalVocabulary find(long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> LearningException.notFound("Regional vocabulary"));
    }

    /** Chuan hoa chuoi tuy chon truoc khi luu bien the. */
    private static String optional(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
