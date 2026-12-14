/**
 * API nhập/xuất bài văn hóa bằng Excel.
 */
package com.sep490.backend.modules.culture.controller.management;

import com.sep490.backend.common.security.ContentPermissions;
import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.culture.service.CultureArticleWorkbookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/** Excel import for culture articles (same flow as the AI scenario workbook). */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/admin/culture/articles/workbook", "/api/content/culture/articles/workbook"})
public class CultureArticleWorkbookManagementController {

    private static final MediaType XLSX = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final CultureArticleWorkbookService workbooks;

    /** Tải file mẫu. */
    @GetMapping("/template")
    @PreAuthorize(ContentPermissions.CULTURE_READ_ACCESS)
    public ResponseEntity<byte[]> template() {
        return ResponseEntity.ok()
                .contentType(XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"culture-article-template.xlsx\"")
                .body(workbooks.template());
    }

    /** Kiểm tra file. */
    @PostMapping(value = "/validate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public Map<String, Object> validate(@RequestParam MultipartFile file) throws IOException {
        return workbooks.validate(file.getBytes(), file.getOriginalFilename());
    }

    /** Nhập thành bản nháp. */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(ContentPermissions.CULTURE_WRITE_ACCESS)
    public Map<String, Object> importDraft(
            @RequestParam MultipartFile file,
            @AuthenticationPrincipal LearnerPrincipal actor
    ) throws IOException {
        return workbooks.importDraft(file.getBytes(), file.getOriginalFilename(), actor != null ? actor.id() : null);
    }
}
