package com.sep490.backend.modules.ai.controller.management;

import com.sep490.backend.common.security.LearnerPrincipal;
import com.sep490.backend.modules.ai.service.AiScenarioWorkbookService;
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

/**
 * API nhập/xuất kịch bản AI bằng Excel.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/admin/ai/scenarios/workbook", "/api/content/ai/scenarios/workbook"})
@PreAuthorize("hasAnyRole('ADMIN','CONTENT_CREATOR')")
public class AiScenarioWorkbookManagementController {

    private static final MediaType XLSX = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final AiScenarioWorkbookService workbooks;

    /** Tải file mẫu. */
    @GetMapping("/template")
    public ResponseEntity<byte[]> template() {
        return ResponseEntity.ok()
                .contentType(XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ai-scenario-template.xlsx\"")
                .body(workbooks.template());
    }

    /** Kiểm tra file. */
    @PostMapping(value = "/validate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CONTENT_CREATOR')")
    public Map<String, Object> validate(@RequestParam MultipartFile file) throws IOException {
        return workbooks.validate(file.getBytes(), file.getOriginalFilename());
    }

    /** Nhập thành bản nháp. */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CONTENT_CREATOR')")
    public Map<String, Object> importDraft(
            @RequestParam MultipartFile file,
            @AuthenticationPrincipal LearnerPrincipal actor
    ) throws IOException {
        return workbooks.importDraft(file.getBytes(), file.getOriginalFilename(), actor != null ? actor.id() : null);
    }
}
