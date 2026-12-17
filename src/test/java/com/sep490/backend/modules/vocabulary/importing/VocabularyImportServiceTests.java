package com.sep490.backend.modules.vocabulary.importing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.exception.LearningException;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.vocabulary.importing.dto.VocabularyImportResponse.Error;
import com.sep490.backend.modules.vocabulary.importing.dto.VocabularyImportResponse.Row;
import com.sep490.backend.modules.vocabulary.importing.dto.VocabularyImportResponse.Type;
import com.sep490.backend.modules.vocabulary.importing.entity.VocabularyImportJob;
import com.sep490.backend.modules.vocabulary.importing.repository.VocabularyImportJobRepository;
import com.sep490.backend.modules.vocabulary.importing.service.VocabularyExcelReader;
import com.sep490.backend.modules.vocabulary.importing.service.VocabularyImportHandler;
import com.sep490.backend.modules.vocabulary.importing.service.VocabularyImportService;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

/**
 * Kiểm thử dịch vụ xem trước và xác nhận nhập từ vựng từ Excel.
 * Loại kiểm thử: Unit Test với repository và transaction giả lập.
 * Bao gồm quyền sở hữu, trạng thái job, giới hạn dữ liệu, kiểm tra lỗi và kết quả nhập.
 */
class VocabularyImportServiceTests {
    private VocabularyImportHandler handler;
    private VocabularyImportJobRepository jobs;
    private VocabularyExcelReader reader;
    private UserRepository users;
    private PlatformTransactionManager transactions;
    private JdbcTemplate jdbc;
    private EntityManager entityManager;
    private VocabularyImportService service;
    private final Type type =
            new Type(
                    "VOCABULARY", "Vocabulary", "VOCABULARY",
                    List.of("word", "part_of_speech"), List.of("word", "part_of_speech"));
    private final LearnerPrincipal owner = new LearnerPrincipal(7L, "owner@test.local", "", true, "CONTENT_CREATOR");

    @BeforeEach
    void setUp() {
        handler = mock(VocabularyImportHandler.class);
        jobs = mock(VocabularyImportJobRepository.class);
        reader = mock(VocabularyExcelReader.class);
        users = mock(UserRepository.class);
        transactions = mock(PlatformTransactionManager.class);
        jdbc = mock(JdbcTemplate.class);
        entityManager = mock(EntityManager.class);
        when(handler.type()).thenReturn(type);
        // TransactionTemplate only needs a status object; persistence itself is mocked here.
        when(transactions.getTransaction(any())).thenReturn(mock(TransactionStatus.class));
        when(jobs.saveAndFlush(any(VocabularyImportJob.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        service =
                new VocabularyImportService(
                        handler,
                        reader,
                        jobs,
                        users,
                        new ObjectMapper(),
                        transactions,
                        jdbc,
                        entityManager,
                        Clock.fixed(Instant.parse("2026-11-10T00:00:00Z"), ZoneOffset.UTC));
    }

    // Trường hợp: Liệt kê loại nhập liệu và yêu cầu loại COURSE không được hỗ trợ.
    // Mong đợi: Chỉ có VOCABULARY; loại không hỗ trợ báo INVALID.
    @Test
    void typesAndTypeRejectUnsupportedModules() {
        assertThat(service.types()).containsExactly(type);
        assertThat(service.type("VOCABULARY")).isEqualTo(type);
        assertKind(() -> service.type("COURSE"), LearningException.Kind.INVALID);
    }

    // Trường hợp: Xem trước file khi không có người thực hiện đã xác thực.
    // Mong đợi: Báo FORBIDDEN trước khi đọc dữ liệu đầu vào.
    @Test
    void previewRequiresAuthenticatedActorBeforeReadingInput() {
        assertKind(
                () -> service.preview("VOCABULARY", new byte[0], "file.xlsx", null),
                LearningException.Kind.FORBIDDEN);
    }

    // Trường hợp: Principal còn tồn tại nhưng tài khoản chủ sở hữu đã bị xóa.
    // Mong đợi: Xem trước báo NOT_FOUND, không tạo job mồ côi.
    @Test
    void previewRejectsAnActorThatNoLongerExists() {
        when(reader.read(any(byte[].class), any(), any()))
                .thenReturn(new VocabularyExcelReader.WorkbookData(List.of(row(2)), List.of()));
        when(handler.validate(any())).thenReturn(List.of());
        when(handler.previewSummary(any())).thenReturn(Map.of());
        when(users.findById(7L)).thenReturn(Optional.empty());

        // Principal con hop le nhung tai khoan da bi xoa thi khong duoc tao import job mo coi.
        assertKind(
                () -> service.preview("VOCABULARY", new byte[] {1}, "words.xlsx", owner),
                LearningException.Kind.NOT_FOUND);
    }

    // Trường hợp: Xem trước một dòng hợp lệ với tên file chứa đường dẫn Windows
    // và tài khoản có tên hiển thị chỉ gồm khoảng trắng.
    // Mong đợi: Job READY, tên file được rút gọn và tên người tạo dùng username.
    @Test
    void previewStoresReadyJobWithSanitizedFilenameAndActorFallback() {
        var parsedRows = List.of(row(2));
        when(reader.read(any(byte[].class), any(), any()))
                .thenReturn(new VocabularyExcelReader.WorkbookData(parsedRows, List.of()));
        when(handler.validate(parsedRows)).thenReturn(List.of());
        when(handler.previewSummary(parsedRows)).thenReturn(Map.of("newWords", 1));
        var user = new User();
        user.setUsername("owner");
        user.setFullName("  "); // blank display name falls back to username
        when(users.findById(7L)).thenReturn(Optional.of(user));

        var response = service.preview("VOCABULARY", new byte[] {1}, "C:\\temp\\words.xlsx", owner);

        assertThat(response.status()).isEqualTo("READY");
        assertThat(response.filename()).isEqualTo("words.xlsx");
        assertThat(response.actorName()).isEqualTo("owner");
        assertThat(response.totalRows()).isOne();
        assertThat(response.validRows()).isOne();
        assertThat(response.canConfirm()).isTrue();
        assertThat(response.summary()).containsEntry("newWords", 1);
    }

    // Trường hợp: File vừa có lỗi cấu trúc vừa có lỗi ở dòng; luồng đọc khác ném IOException.
    // Mong đợi: Gộp hai lỗi, trạng thái VALIDATION_FAILED, mọi dòng bị tính lỗi;
    // lỗi đọc luồng được báo INVALID.
    @Test
    void previewCombinesReaderAndDomainErrorsAndHandlesReadFailure() throws Exception {
        var parsedRows = List.of(row(2));
        var fileError = new Error("VOCABULARY", 0, "file", "bad workbook");
        var rowError = new Error("VOCABULARY", 2, "word", "required");
        when(reader.read(any(byte[].class), any(), any()))
                .thenReturn(new VocabularyExcelReader.WorkbookData(parsedRows, List.of(fileError)));
        when(handler.validate(parsedRows)).thenReturn(List.of(rowError));
        var user = new User();
        user.setFullName("Content Admin");
        when(users.findById(7L)).thenReturn(Optional.of(user));

        var response = service.preview("VOCABULARY", new byte[] {1}, null, owner);

        assertThat(response.status()).isEqualTo("VALIDATION_FAILED");
        assertThat(response.filename()).isEqualTo("upload.xlsx");
        assertThat(response.errorRows()).isOne(); // file errors invalidate every parsed row
        assertThat(response.errors()).hasSize(2);
        assertThat(response.summary()).isEmpty();

        InputStream broken = mock(InputStream.class);
        when(broken.readNBytes(anyInt())).thenThrow(new IOException("stream closed"));
        assertKind(
                () -> service.preview("VOCABULARY", broken, "words.xlsx", owner),
                LearningException.Kind.INVALID);
    }

    // Trường hợp: Lấy lịch sử với trang -2 và kích thước 500.
    // Mong đợi: Giới hạn về trang 0, 100 mục và ẩn chi tiết dòng/lỗi của job.
    @Test
    void historyClampsPageAndSizeAndOmitsStoredRowDetails() {
        var job = job("job-1", 7L, "READY");
        when(jobs.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(job)));

        var page = service.history(-2, 500);

        var pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(jobs).findAll(pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isZero();
        assertThat(pageable.getValue().getPageSize()).isEqualTo(100);
        assertThat(page.getContent()).singleElement()
                .satisfies(response -> {
                    assertThat(response.rows()).isEmpty();
                    assertThat(response.errors()).isEmpty();
                });
    }

    // Trường hợp: Xem chi tiết job đã lưu và ID không tồn tại.
    // Mong đợi: Trả đúng job; ID thiếu báo NOT_FOUND.
    @Test
    void detailReturnsStoredDataOrNotFound() {
        var job = job("job-1", 7L, "READY");
        when(jobs.findById("job-1")).thenReturn(Optional.of(job));
        when(jobs.findById("missing")).thenReturn(Optional.empty());

        assertThat(service.detail("job-1").id()).isEqualTo("job-1");
        assertKind(() -> service.detail("missing"), LearningException.Kind.NOT_FOUND);
    }

    // Trường hợp: Sửa preview của người khác, job đã nhập, dòng số 1,
    // dòng trùng số và danh sách dòng null.
    // Mong đợi: Lần lượt báo FORBIDDEN, CONFLICT hoặc INVALID theo điều kiện.
    @Test
    void updatePreviewEnforcesOwnerEditableStatusAndValidRowNumbers() {
        var foreign = job("foreign", 8L, "READY");
        when(jobs.lockById("foreign")).thenReturn(Optional.of(foreign));
        assertKind(
                () -> service.updatePreview("foreign", List.of(row(2)), owner),
                LearningException.Kind.FORBIDDEN);

        var completed = job("completed", 7L, "IMPORTED");
        when(jobs.lockById("completed")).thenReturn(Optional.of(completed));
        assertKind(
                () -> service.updatePreview("completed", List.of(row(2)), owner),
                LearningException.Kind.CONFLICT);

        var editable = job("editable", 7L, "READY");
        when(jobs.lockById("editable")).thenReturn(Optional.of(editable));
        assertKind(
                () -> service.updatePreview("editable", List.of(row(1)), owner),
                LearningException.Kind.INVALID);
        assertKind(
                () -> service.updatePreview("editable", List.of(row(2), row(2)), owner),
                LearningException.Kind.INVALID);
        assertKind(
                () -> service.updatePreview("editable", null, owner),
                LearningException.Kind.INVALID);
    }

    // Trường hợp: Sửa job không tồn tại hoặc gửi dòng null, số dòng 20002,
    // ô văn bản dài 10001 ký tự.
    // Mong đợi: Job thiếu báo NOT_FOUND; các dữ liệu vượt giới hạn báo INVALID.
    @Test
    void updatePreviewRejectsMissingJobNullRowsOutOfRangeRowsAndOversizedCells() {
        when(jobs.lockById("missing")).thenReturn(Optional.empty());
        assertKind(
                () -> service.updatePreview("missing", List.of(row(2)), owner),
                LearningException.Kind.NOT_FOUND);

        var editable = job("editable-limits", 7L, "READY");
        when(jobs.lockById("editable-limits")).thenReturn(Optional.of(editable));
        assertKind(
                () -> service.updatePreview("editable-limits", java.util.Arrays.asList((Row) null), owner),
                LearningException.Kind.INVALID);
        assertKind(
                () -> service.updatePreview("editable-limits", List.of(row(20002)), owner),
                LearningException.Kind.INVALID);
        var oversized = new Row(2, Map.of("word", "x".repeat(10001)));
        assertKind(
                () -> service.updatePreview("editable-limits", List.of(oversized), owner),
                LearningException.Kind.INVALID);
    }

    // Trường hợp: Sửa job lỗi kiểm tra bằng một dòng hợp lệ có khoảng trắng dư.
    // Mong đợi: Giá trị được trim, bổ sung cột trống, job trở lại READY và chưa hoàn tất.
    @Test
    void updatePreviewSanitizesValuesAndRecomputesStatus() {
        var editable = job("editable", 7L, "VALIDATION_FAILED");
        when(jobs.lockById("editable")).thenReturn(Optional.of(editable));
        var requested = List.of(new Row(2, Map.of("word", "  xin chào  ")));
        when(handler.validate(any())).thenReturn(List.of());
        when(handler.previewSummary(any())).thenReturn(Map.of("newWords", 1));

        var response = service.updatePreview("editable", requested, owner);

        assertThat(response.status()).isEqualTo("READY");
        assertThat(response.rows()).singleElement().satisfies(row -> {
            assertThat(row.values().get("word")).isEqualTo("xin chào");
            assertThat(row.values().get("part_of_speech")).isEmpty();
        });
        assertThat(response.validRows()).isOne();
        assertThat(editable.getCompletedAt()).isNull();
    }

    // Trường hợp: Xác nhận job của người khác, job VALIDATION_FAILED và job đã IMPORTED.
    // Mong đợi: Báo FORBIDDEN, CONFLICT; job đã xong trả lại IMPORTED không nhập lại.
    @Test
    void confirmRejectsForeignAndInvalidStateButReturnsCompletedJobIdempotently() {
        var foreign = job("foreign", 8L, "READY");
        when(jobs.findById("foreign")).thenReturn(Optional.of(foreign));
        when(jobs.lockById("foreign")).thenReturn(Optional.of(foreign));
        assertKind(() -> service.confirm("foreign", owner), LearningException.Kind.FORBIDDEN);

        var invalid = job("invalid", 7L, "VALIDATION_FAILED");
        when(jobs.findById("invalid")).thenReturn(Optional.of(invalid));
        when(jobs.lockById("invalid")).thenReturn(Optional.of(invalid));
        assertKind(() -> service.confirm("invalid", owner), LearningException.Kind.CONFLICT);

        var completed = job("completed", 7L, "IMPORTED");
        completed.setImportedRows(1);
        when(jobs.findById("completed")).thenReturn(Optional.of(completed));
        when(jobs.lockById("completed")).thenReturn(Optional.of(completed));
        assertThat(service.confirm("completed", owner).status()).isEqualTo("IMPORTED");
    }

    // Trường hợp: Job thiếu ngay từ đầu hoặc biến mất sau bước lấy khóa.
    // Mong đợi: Cả hai lần xác nhận đều báo NOT_FOUND.
    @Test
    void confirmRejectsMissingJobBothBeforeAndAfterLocking() {
        when(jobs.findById("missing-before-lock")).thenReturn(Optional.empty());
        assertKind(
                () -> service.confirm("missing-before-lock", owner),
                LearningException.Kind.NOT_FOUND);

        var disappeared = job("missing-after-lock", 7L, "READY");
        when(jobs.findById("missing-after-lock")).thenReturn(Optional.of(disappeared));
        when(jobs.lockById("missing-after-lock")).thenReturn(Optional.empty());
        assertKind(
                () -> service.confirm("missing-after-lock", owner),
                LearningException.Kind.NOT_FOUND);
    }

    // Trường hợp: Dữ liệu READY phát sinh lỗi xác thực ở lần kiểm tra cuối.
    // Mong đợi: Không ghi dữ liệu, chuyển VALIDATION_FAILED và trả lỗi cột word.
    @Test
    void confirmStopsAndStoresFreshValidationErrorsBeforeWriting() {
        var ready = job("invalid-after-preview", 7L, "READY");
        ready.setPayload(new ObjectMapper().valueToTree(List.of(row(2))).toString());
        when(jobs.findById("invalid-after-preview")).thenReturn(Optional.of(ready));
        when(jobs.lockById("invalid-after-preview")).thenReturn(Optional.of(ready));
        when(handler.validate(any()))
                .thenReturn(List.of(new Error("VOCABULARY", 2, "word", "required")));

        // Du lieu co the da thay doi sau preview, nen confirm bat buoc validate lan cuoi.
        var response = service.confirm("invalid-after-preview", owner);

        assertThat(response.status()).isEqualTo("VALIDATION_FAILED");
        assertThat(response.errorRows()).isOne();
        assertThat(response.canConfirm()).isFalse();
        assertThat(response.errors()).singleElement()
                .satisfies(error -> assertThat(error.column()).isEqualTo("word"));
    }

    // Trường hợp: Đọc hai job IMPORTED cũ có mục trùng từ hoặc biến thể vùng miền.
    // Mong đợi: Hiển thị IMPORTED_WITH_SKIPS khi đã nhập một dòng, SKIPPED khi bỏ qua hết.
    @Test
    void detailResolvesLegacyImportedStatusFromDuplicateSummary() {
        var partiallyImported = job("legacy-partial", 7L, "IMPORTED");
        partiallyImported.setImportedRows(1);
        partiallyImported.setSummary(
                new ObjectMapper()
                        .valueToTree(Map.of("duplicateWords", List.of("xin")))
                        .toString());
        var fullySkipped = job("legacy-skipped", 7L, "IMPORTED");
        fullySkipped.setSummary(
                new ObjectMapper()
                        .valueToTree(Map.of("duplicateRegionalVariants", List.of("chao")))
                        .toString());
        when(jobs.findById("legacy-partial")).thenReturn(Optional.of(partiallyImported));
        when(jobs.findById("legacy-skipped")).thenReturn(Optional.of(fullySkipped));

        assertThat(service.detail("legacy-partial").status()).isEqualTo("IMPORTED_WITH_SKIPS");
        assertThat(service.detail("legacy-skipped").status()).isEqualTo("SKIPPED");
    }

    // Trường hợp: Xác nhận job hợp lệ, handler nhập một dòng và bỏ qua từ trùng.
    // Mong đợi: Trả IMPORTED_WITH_SKIPS, một dòng đã nhập và flush EntityManager.
    @Test
    void confirmRevalidatesThenImportsAndResolvesSkippedDuplicates() {
        var ready = job("ready", 7L, "READY");
        ready.setPayload(new ObjectMapper().valueToTree(List.of(row(2))).toString());
        when(jobs.findById("ready")).thenReturn(Optional.of(ready));
        when(jobs.lockById("ready")).thenReturn(Optional.of(ready));
        when(handler.validate(any())).thenReturn(List.of());
        when(handler.write(any()))
                .thenReturn(
                        new VocabularyImportHandler.WriteResult(
                                1, Map.of("duplicateWords", List.of("xin"))));

        var response = service.confirm("ready", owner);

        assertThat(response.status()).isEqualTo("IMPORTED_WITH_SKIPS");
        assertThat(response.importedRows()).isOne();
        assertThat(response.success()).isTrue();
        verify(entityManager).flush();
    }

    // Trường hợp: Ghi dữ liệu thất bại do ngoại lệ từ handler.
    // Mong đợi: Job được ghi nhận FAILED, không có dòng nhập và lỗi thuộc cột database.
    @Test
    void confirmRollsBackWriteAndPersistsFailedStatus() {
        var ready = job("failed", 7L, "READY");
        ready.setPayload(new ObjectMapper().valueToTree(List.of(row(2))).toString());
        when(jobs.findById("failed")).thenReturn(Optional.of(ready));
        // First lock belongs to the import transaction, second to the failure transaction.
        when(jobs.lockById("failed")).thenReturn(Optional.of(ready), Optional.of(ready));
        when(handler.validate(any())).thenReturn(List.of());
        when(handler.write(any())).thenThrow(new IllegalStateException("database unavailable"));

        var response = service.confirm("failed", owner);

        assertThat(response.status()).isEqualTo("FAILED");
        assertThat(response.importedRows()).isZero();
        assertThat(response.errors()).singleElement()
                .satisfies(error -> assertThat(error.column()).isEqualTo("database"));
    }

    private static Row row(int number) {
        return new Row(number, Map.of("word", "xin", "part_of_speech", "noun"));
    }

    private static VocabularyImportJob job(String id, long actor, String status) {
        var job = new VocabularyImportJob();
        job.setId(id);
        job.setModule("VOCABULARY");
        job.setFilename("file.xlsx");
        job.setActorId(actor);
        job.setActorName("Owner");
        job.setStatus(status);
        job.setPayload("[]");
        job.setDiagnostics("[]");
        job.setSummary("{}");
        job.setCreatedAt(Instant.parse("2026-11-10T00:00:00Z"));
        return job;
    }

    private static void assertKind(Runnable action, LearningException.Kind expected) {
        assertThatThrownBy(action::run)
                .isInstanceOfSatisfying(
                        LearningException.class,
                        error -> assertThat(error.kind()).isEqualTo(expected));
    }
}
