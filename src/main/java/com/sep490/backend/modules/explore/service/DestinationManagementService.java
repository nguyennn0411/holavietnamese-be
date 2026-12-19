package com.sep490.backend.modules.explore.service;

import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.dto.request.ContentReviewRequest;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.explore.dto.request.DestinationManagementRequest;
import com.sep490.backend.modules.explore.dto.request.DestinationRequest;
import com.sep490.backend.modules.explore.dto.response.DestinationManagementResponse;
import com.sep490.backend.modules.explore.dto.response.DestinationResponse;
import com.sep490.backend.modules.explore.entity.Destination;
import com.sep490.backend.modules.explore.entity.enums.DestinationStatus;
import com.sep490.backend.modules.explore.entity.enums.VietnamRegion;
import com.sep490.backend.modules.explore.mapper.DestinationMapper;
import com.sep490.backend.modules.explore.repository.DestinationRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

/**
 * Nghiệp vụ quản trị điểm đến (vòng đời duyệt).
 */
@Service
@Transactional(readOnly = true)
public class DestinationManagementService {

    private final DestinationRepository repository;
    private final DestinationExploreService explore;
    private final DestinationLandmarkService landmarkService;
    private final EntityManager entityManager;
    private final AuditLogPort auditLog;
    private final NotificationPort notifications;

    @Autowired
    public DestinationManagementService(
            DestinationRepository repository,
            DestinationExploreService explore,
            DestinationLandmarkService landmarkService,
            EntityManager entityManager,
            AuditLogPort auditLog,
            NotificationPort notifications) {
        this.repository = repository;
        this.explore = explore;
        this.landmarkService = landmarkService;
        this.entityManager = entityManager;
        this.auditLog = auditLog;
        this.notifications = notifications;
    }

    public DestinationManagementService(
            DestinationRepository repository,
            DestinationExploreService explore,
            DestinationLandmarkService landmarkService) {
        this(repository, explore, landmarkService, null, null, null);
    }

    // Luu dia diem va lien ket cung nhau de co the rollback khi du lieu khong hop le.
    /** Luu dia diem va cac lien ket trong cung transaction de rollback cung nhau. */
    @Transactional
    public DestinationManagementResponse updateManagement(
            long id, DestinationManagementRequest request) {
        var destination = updateDraft(id, request.destination());
        var content = explore.save(id, request.exploreContent());
        var landmarks = landmarkService.syncLandmarks(id, request.landmarks());
        var destinationWithLandmarks =
                new DestinationResponse(
                        destination.id(),
                        destination.nameVi(),
                        destination.nameEn(),
                        destination.slug(),
                        destination.region(),
                        destination.shortDescriptionVi(),
                        destination.shortDescriptionEn(),
                        destination.descriptionVi(),
                        destination.descriptionEn(),
                        destination.imageUrl(),
                        destination.recommendedLevel(),
                        destination.topic(),
                        destination.status(),
                        destination.publishedAt(),
                        destination.archivedAt(),
                        destination.createdAt(),
                        destination.updatedAt(),
                        landmarks);
        return new DestinationManagementResponse(destinationWithLandmarks, content, landmarks);
    }

    /** Truy van du lieu theo bo loc va gioi han kich thuoc trang. */
    public Page<DestinationResponse> searchPage(
            String keyword, DestinationStatus status, VietnamRegion region, int page, int size) {
        return searchPage(keyword, status, null, region, page, size);
    }

    public Page<DestinationResponse> searchPage(
            String keyword,
            DestinationStatus status,
            String editRequestStatus,
            VietnamRegion region,
            int page,
            int size) {
        return repository
                .searchPage(keyword, status, editRequestStatus, region, page, size)
                .map(DestinationMapper::toResponse);
    }

    /** Lay chi tiet noi dung theo ID. */
    public DestinationResponse findById(Long id) {
        var entity =
                repository
                        .findById(id)
                        .orElseThrow(() -> LearningException.notFound("Destination"));
        return DestinationMapper.toResponse(
                entity, landmarkService.listByDestinationId(entity.getId()));
    }

    /** Tao noi dung moi voi cac gia tri mac dinh hien tai. */
    @Transactional
    public DestinationResponse create(DestinationRequest request) {
        String slug = normalizeSlug(request.slug());

        if (repository.existsBySlug(slug)) {
            throw slugConflict();
        }

        DestinationStatus status =
                request.status() == null ? DestinationStatus.DRAFT : request.status();

        Instant now = Instant.now();

        DestinationResponse destination =
                new DestinationResponse(
                        null,
                        request.nameVi().trim(),
                        request.nameEn().trim(),
                        slug,
                        request.region(),
                        trimToNull(request.shortDescriptionVi()),
                        trimToNull(request.shortDescriptionEn()),
                        trimToNull(request.descriptionVi()),
                        trimToNull(request.descriptionEn()),
                        trimToNull(request.imageUrl()),
                        normalizeLevel(request.recommendedLevel()),
                        trimToNull(request.topic()),
                        status,
                        status == DestinationStatus.PUBLISHED ? now : null,
                        status == DestinationStatus.ARCHIVED ? now : null,
                        null,
                        null);

        return DestinationMapper.toResponse(saveDestination(destination));
    }

    /** Tao ban nhap va chan viec tu gan trang thai xuat ban. */
    @Transactional
    public DestinationResponse createDraft(DestinationRequest request) {
        if (request.status() != null && request.status() != DestinationStatus.DRAFT) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "Nội dung mới phải được lưu ở trạng thái DRAFT.");
        }
        return create(request);
    }

    /** Cap nhat noi dung sau khi kiem tra du lieu va trang thai hien tai. */
    @Transactional
    public DestinationResponse update(Long id, DestinationRequest request) {
        DestinationResponse current = findDestination(id);

        String slug = normalizeSlug(request.slug());

        if (repository.existsBySlugExceptId(slug, id)) {
            throw slugConflict();
        }

        DestinationStatus status = request.status() == null ? current.status() : request.status();

        Instant publishedAt = current.publishedAt();
        Instant archivedAt = current.archivedAt();

        if (status == DestinationStatus.PUBLISHED
                && current.status() != DestinationStatus.PUBLISHED
                && publishedAt == null) {
            publishedAt = Instant.now();
        }

        if (status == DestinationStatus.ARCHIVED
                && current.status() != DestinationStatus.ARCHIVED
                && archivedAt == null) {
            archivedAt = Instant.now();
        }

        DestinationResponse updated =
                new DestinationResponse(
                        current.id(),
                        request.nameVi().trim(),
                        request.nameEn().trim(),
                        slug,
                        request.region(),
                        trimToNull(request.shortDescriptionVi()),
                        trimToNull(request.shortDescriptionEn()),
                        trimToNull(request.descriptionVi()),
                        trimToNull(request.descriptionEn()),
                        trimToNull(request.imageUrl()),
                        request.recommendedLevel() == null
                                ? current.recommendedLevel()
                                : normalizeLevel(request.recommendedLevel()),
                        request.topic() == null
                                ? current.topic()
                                : trimToNull(request.topic()),
                        status,
                        publishedAt,
                        archivedAt,
                        current.createdAt(),
                        current.updatedAt());

        return DestinationMapper.toResponse(saveDestination(updated));
    }

    /** Chi cho phep chinh sua noi dung dang o trang thai ban nhap. */
    @Transactional
    public DestinationResponse updateDraft(Long id, DestinationRequest request) {
        var current = findDestination(id);
        if (current.status() != DestinationStatus.DRAFT) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT, "Chỉ nội dung DRAFT mới được chỉnh sửa.");
        }
        if (request.status() != null && request.status() != DestinationStatus.DRAFT) {
            throw new LearningException(
                    LearningException.Kind.INVALID,
                    "Hãy dùng thao tác gửi duyệt thay vì thay đổi trạng thái trong biểu mẫu.");
        }
        return update(id, request);
    }

    /** Chuyen ban nhap sang cho duyet sau khi kiem tra trang thai. */
    @Transactional
    public DestinationResponse submitReview(Long id) {
        return submitReview(id, null);
    }

    @Transactional
    public DestinationResponse submitReview(Long id, LearnerPrincipal actor) {
        Destination entity = findLockedEntity(id);
        if (entity.getStatus() != DestinationStatus.DRAFT) {
            throw invalidTransition(entity.getStatus(), DestinationStatus.PENDING_REVIEW);
        }
        entity.setStatus(DestinationStatus.PENDING_REVIEW);
        entity.setEditRequestStatus(null);
        entity.setEditRequestReason(null);
        entity.setEditRequestReviewNote(null);
        Destination saved = repository.saveAndFlush(entity);
        recordAudit(
                "SUBMIT_DESTINATION",
                "/api/content/destinations/" + saved.getId(),
                "status=PENDING_REVIEW");
        notifyRole(
                "ADMIN",
                NotificationMessage.mandatory(
                                "Điểm đến mới đang chờ duyệt",
                                "Điểm đến \""
                                        + saved.getNameVi()
                                        + "\" vừa được gửi để phê duyệt.",
                                NotificationType.CONTENT_REVIEW,
                                "/admin/destinations/" + saved.getId())
                        .withEnglish(
                                "Destination awaiting review",
                                "The destination \""
                                        + saved.getNameEn()
                                        + "\" was submitted for approval.")
                        .withEvent(NotificationEventCode.CONTENT_REVIEW_SUBMITTED));
        return DestinationMapper.toResponse(
                saved, landmarkService.listByDestinationId(saved.getId()));
    }

    /** Luu tru noi dung theo quy tac chuyen trang thai hien tai. */
    @Transactional
    public DestinationResponse archive(Long id) {
        var current = findDestination(id);
        if (current.status() == DestinationStatus.PENDING_REVIEW)
            throw new LearningException(
                    LearningException.Kind.CONFLICT, "Nội dung đang chờ duyệt không thể lưu trữ.");
        if (current.status() == DestinationStatus.ARCHIVED) return current;
        return changeStatus(current, DestinationStatus.ARCHIVED);
    }

    /** Khoi phuc noi dung da luu tru: ve PUBLISHED neu tung xuat ban, nguoc lai DRAFT. */
    @Transactional
    public DestinationResponse restore(Long id) {
        var current = findDestination(id);
        if (current.status() != DestinationStatus.ARCHIVED)
            throw invalidTransition(current.status(), DestinationStatus.DRAFT);
        DestinationStatus target =
                current.publishedAt() != null
                        ? DestinationStatus.PUBLISHED
                        : DestinationStatus.DRAFT;
        return changeStatus(current, target);
    }

    /** Chuyen noi dung da xuat ban ve ban nhap de chinh sua (chi Admin). */
    @Transactional
    public DestinationResponse revise(Long id) {
        var current = findDestination(id);
        if (current.status() != DestinationStatus.PUBLISHED)
            throw invalidTransition(current.status(), DestinationStatus.DRAFT);
        return changeStatus(current, DestinationStatus.DRAFT);
    }

    /** Content Creator gui yeu cau mo chinh sua diem den da xuat ban. Diem den van giu PUBLISHED. */
    @Transactional
    public DestinationResponse requestEdit(Long id, String reason, LearnerPrincipal actor) {
        String cleanReason = trimToNull(reason);
        if (cleanReason == null) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Vui lòng nhập lý do cần chỉnh sửa điểm đến.");
        }
        if (cleanReason.length() > 2000) {
            throw new LearningException(
                    LearningException.Kind.INVALID, "Lý do chỉnh sửa tối đa 2000 ký tự.");
        }

        Destination entity = findLockedEntity(id);
        if (entity.getStatus() != DestinationStatus.PUBLISHED) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ điểm đến đã xuất bản mới cần gửi yêu cầu mở chỉnh sửa.");
        }
        if ("PENDING".equals(entity.getEditRequestStatus())) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Yêu cầu mở chỉnh sửa của điểm đến này đang chờ Admin duyệt.");
        }

        entity.setEditRequestStatus("PENDING");
        entity.setEditRequestReason(cleanReason);
        entity.setEditRequestedBy(actor != null ? actor.id() : null);
        entity.setEditRequestedAt(Instant.now());
        entity.setEditRequestReviewedBy(null);
        entity.setEditRequestReviewNote(null);
        entity.setEditRequestReviewedAt(null);
        Destination saved = repository.saveAndFlush(entity);

        recordAudit(
                "REQUEST_EDIT_DESTINATION",
                "/api/content/destinations/" + saved.getId(),
                "reason=" + cleanReason);
        notifyRole(
                "ADMIN",
                NotificationMessage.mandatory(
                                "Yêu cầu chỉnh sửa điểm đến đã xuất bản",
                                "Content Creator yêu cầu mở chỉnh sửa điểm đến \""
                                        + saved.getNameVi()
                                        + "\". Lý do: "
                                        + cleanReason,
                                NotificationType.CONTENT_REVIEW,
                                "/admin/destinations/" + saved.getId())
                        .withEnglish(
                                "Edit request for a published destination",
                                "A Content Creator asked to edit \""
                                        + saved.getNameEn()
                                        + "\". Reason: "
                                        + cleanReason)
                        .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_REQUEST));
        return DestinationMapper.toResponse(
                saved, landmarkService.listByDestinationId(saved.getId()));
    }

    /** Admin duyet (chuyen ve DRAFT) hoac tu choi (giu PUBLISHED, bat buoc ghi chu) yeu cau sua. */
    @Transactional
    public DestinationResponse reviewEditRequest(
            Long id, String decision, String note, LearnerPrincipal actor) {
        Destination entity = findLockedEntity(id);
        if (entity.getStatus() != DestinationStatus.PUBLISHED) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Điểm đến này không còn ở trạng thái đã xuất bản.");
        }
        if (!"PENDING".equals(entity.getEditRequestStatus())) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Không có yêu cầu mở chỉnh sửa nào đang chờ duyệt cho điểm đến này.");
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
            entity.setStatus(DestinationStatus.DRAFT);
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
        Destination saved = repository.saveAndFlush(entity);

        recordAudit(
                approved ? "APPROVE_DESTINATION_EDIT_REQUEST" : "REJECT_DESTINATION_EDIT_REQUEST",
                "/api/admin/destinations/" + saved.getId(),
                "status=" + saved.getStatus());
        if (saved.getEditRequestedBy() != null) {
            notifyUser(
                    saved.getEditRequestedBy(),
                    NotificationMessage.mandatory(
                                    approved
                                            ? "Đã mở quyền chỉnh sửa điểm đến"
                                            : "Yêu cầu chỉnh sửa điểm đến bị từ chối",
                                    approved
                                            ? "Yêu cầu chỉnh sửa điểm đến \""
                                                    + saved.getNameVi()
                                                    + "\" đã được duyệt. Điểm đến đã chuyển về Bản nháp để bạn chỉnh sửa và gửi duyệt lại."
                                            : "Yêu cầu chỉnh sửa điểm đến \""
                                                    + saved.getNameVi()
                                                    + "\" đã bị từ chối. Phản hồi: "
                                                    + cleanNote,
                                    NotificationType.CONTENT_REVIEW,
                                    "/content/destinations/" + saved.getId())
                            .withEnglish(
                                    approved
                                            ? "Destination editing unlocked"
                                            : "Destination edit request rejected",
                                    approved
                                            ? "Your edit request for \""
                                                    + saved.getNameEn()
                                                    + "\" was approved. The destination is back in Draft for editing and resubmission."
                                            : "Your edit request for \""
                                                    + saved.getNameEn()
                                                    + "\" was rejected. Feedback: "
                                                    + cleanNote)
                            .withEvent(NotificationEventCode.CONTENT_REVIEW_EDIT_DECISION));
        }
        return DestinationMapper.toResponse(
                saved, landmarkService.listByDestinationId(saved.getId()));
    }

    /** Phe duyet hoac tra noi dung ve ban nhap theo quyet dinh kiem duyet. */
    @Transactional
    public DestinationResponse review(Long id, ContentReviewRequest.Decision decision) {
        return review(id, decision, null);
    }

    @Transactional
    public DestinationResponse review(
            Long id, ContentReviewRequest.Decision decision, LearnerPrincipal actor) {
        Destination entity = findLockedEntity(id);
        if (entity.getStatus() != DestinationStatus.PENDING_REVIEW) {
            throw new LearningException(
                    LearningException.Kind.CONFLICT,
                    "Chỉ nội dung PENDING_REVIEW mới có thể được duyệt.");
        }
        boolean approved = decision == ContentReviewRequest.Decision.APPROVE;
        if (approved) {
            entity.setStatus(DestinationStatus.PUBLISHED);
            entity.setPublishedAt(Instant.now());
        } else {
            entity.setStatus(DestinationStatus.DRAFT);
        }
        Destination saved = repository.saveAndFlush(entity);
        recordAudit(
                approved ? "APPROVE_DESTINATION" : "REJECT_DESTINATION",
                "/api/admin/destinations/" + saved.getId(),
                "status=" + saved.getStatus());
        if (saved.getEditRequestedBy() != null) {
            notifyUser(
                    saved.getEditRequestedBy(),
                    NotificationMessage.mandatory(
                                    approved
                                            ? "Điểm đến đã được phê duyệt"
                                            : "Điểm đến cần chỉnh sửa thêm",
                                    approved
                                            ? "Điểm đến \""
                                                    + saved.getNameVi()
                                                    + "\" đã được phê duyệt và xuất bản."
                                            : "Điểm đến \""
                                                    + saved.getNameVi()
                                                    + "\" đã được trả về Bản nháp để chỉnh sửa.",
                                    NotificationType.CONTENT_REVIEW,
                                    "/content/destinations/" + saved.getId())
                            .withEnglish(
                                    approved ? "Destination approved" : "Destination returned to draft",
                                    approved
                                            ? "The destination \""
                                                    + saved.getNameEn()
                                                    + "\" was approved and published."
                                            : "The destination \""
                                                    + saved.getNameEn()
                                                    + "\" was returned to Draft for revision.")
                            .withEvent(NotificationEventCode.CONTENT_REVIEW_DECISION));
        }
        return DestinationMapper.toResponse(
                saved, landmarkService.listByDestinationId(saved.getId()));
    }

    /** Doi trang thai va thoi diem xuat ban hoac luu tru theo quy tac cu. */
    private DestinationResponse changeStatus(
            DestinationResponse current, DestinationStatus status) {
        var now = Instant.now();
        var changed =
                new DestinationResponse(
                        current.id(),
                        current.nameVi(),
                        current.nameEn(),
                        current.slug(),
                        current.region(),
                        current.shortDescriptionVi(),
                        current.shortDescriptionEn(),
                        current.descriptionVi(),
                        current.descriptionEn(),
                        current.imageUrl(),
                        current.recommendedLevel(),
                        current.topic(),
                        status,
                        status == DestinationStatus.PUBLISHED ? now : current.publishedAt(),
                        status == DestinationStatus.ARCHIVED ? now : current.archivedAt(),
                        current.createdAt(),
                        current.updatedAt());
        return DestinationMapper.toResponse(saveDestination(changed));
    }

    /** Tao loi cho thao tac chuyen trang thai khong hop le. */
    private static LearningException invalidTransition(
            DestinationStatus from, DestinationStatus to) {
        return new LearningException(
                LearningException.Kind.CONFLICT,
                "Không thể chuyển trạng thái từ " + from + " sang " + to + ".");
    }

    /** Tim dia diem theo ID va tra loi neu khong ton tai. */
    private DestinationResponse findDestination(Long id) {
        return repository
                .findById(id)
                .map(DestinationMapper::toResponse)
                .orElseThrow(() -> LearningException.notFound("Destination"));
    }

    private Destination findLockedEntity(Long id) {
        if (entityManager == null) {
            return repository
                    .findById(id)
                    .orElseThrow(() -> LearningException.notFound("Destination"));
        }
        Destination entity =
                entityManager.find(Destination.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (entity == null) {
            throw LearningException.notFound("Destination");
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

    /** Tao loi khi slug dia diem da duoc su dung. */
    private static LearningException slugConflict() {
        return new LearningException(
                LearningException.Kind.CONFLICT, "Destination slug already exists.");
    }

    /** Chuan hoa slug truoc khi kiem tra trung va luu du lieu. */
    private static String normalizeSlug(String slug) {
        return slug.trim().toLowerCase(Locale.ROOT);
    }

    /** Chuan hoa gia tri tuy chon, giu quy uoc null cua du lieu cu. */
    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String normalizeLevel(String value) {
        String level = trimToNull(value);
        return level == null ? null : level.toUpperCase(Locale.ROOT);
    }

    /** Gan du lieu dia diem vao entity va luu trong transaction cua thao tac quan tri. */
    private Destination saveDestination(DestinationResponse destination) {
        var entity =
                destination.id() == null
                        ? new Destination()
                        : repository.findById(destination.id()).orElseThrow();
        DestinationMapper.updateEntity(entity, destination);
        return repository.saveAndFlush(entity);
    }
}
