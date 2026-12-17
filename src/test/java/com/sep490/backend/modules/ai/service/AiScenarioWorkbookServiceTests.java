package com.sep490.backend.modules.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.modules.ai.entity.AiScenario;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Kiểm thử mẫu Excel và nhập nháp kịch bản AI.
 * Loại kiểm thử: Unit Test với repository giả lập.
 * Bao gồm workbook mẫu, quyền sở hữu bản nháp và xác thực file/ô bắt buộc.
 */
class AiScenarioWorkbookServiceTests {

    private AiScenarioRepository scenarioRepository;
    private AiScenarioWorkbookService service;

    @BeforeEach
    void setUp() {
        scenarioRepository = mock(AiScenarioRepository.class);
        when(scenarioRepository.save(any(AiScenario.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new AiScenarioWorkbookService(scenarioRepository, new ObjectMapper());
    }

    // Trường hợp: Xuất workbook mẫu chứa sheet hướng dẫn và hai kịch bản.
    // Mong đợi: File XLSX đọc được, validate hợp lệ và summary đếm hai kịch bản.
    @Test
    void templateGeneratesValidWorkbookWithSampleScenarios() throws Exception {
        byte[] bytes = service.template();
        assertThat(bytes).isNotEmpty();

        try (var wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertThat(wb.getSheet("HUONG_DAN")).isNotNull();
            assertThat(wb.getSheet("SCENARIOS")).isNotNull();
            assertThat(wb.getSheet("SCENARIOS").getLastRowNum()).isEqualTo(2);
        }

        Map<String, Object> report = service.validate(bytes, "ai-scenario-template.xlsx");
        assertThat(report.get("valid")).isEqualTo(true);
        assertThat((List<?>) report.get("errors")).isEmpty();
        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) report.get("summary");
        assertThat(summary).containsEntry("scenarios", 2);
    }

    // Trường hợp: Nhập workbook mẫu cho người tạo ID 42.
    // Mong đợi: Lưu hai kịch bản DRAFT thuộc ID 42 với tên/vai trò/chủ đề mẫu.
    @Test
    void importDraftCreatesDraftScenariosOwnedByActor() {
        byte[] bytes = service.template();

        Map<String, Object> result = service.importDraft(bytes, "ai-scenario-template.xlsx", 42L);
        assertThat(result.get("valid")).isEqualTo(true);
        assertThat(result.get("importedCount")).isEqualTo(2);

        ArgumentCaptor<AiScenario> captor = ArgumentCaptor.forClass(AiScenario.class);
        verify(scenarioRepository, times(2)).save(captor.capture());

        List<AiScenario> saved = captor.getAllValues();
        assertThat(saved).hasSize(2);
        assertThat(saved.get(0).getStatus()).isEqualTo("DRAFT");
        assertThat(saved.get(0).getCreatedBy()).isEqualTo(42L);
        assertThat(saved.get(0).getTitleVi()).isEqualTo("Gọi món tại quán Phở Hà Nội");
        assertThat(saved.get(0).getAiRoleName()).isEqualTo("Cô Lan");
        assertThat(saved.get(1).getTopic()).isEqualTo("shopping");
    }

    // Trường hợp: File CSV sai định dạng hoặc XLSX thiếu aiRoleName.
    // Mong đợi: Validate trả false và nhập file thiếu trường ném ContentException.
    @Test
    void validateRejectsInvalidExtensionAndMissingRequiredFields() throws Exception {
        Map<String, Object> badExt = service.validate(new byte[]{1, 2, 3}, "bad.csv");
        assertThat(badExt.get("valid")).isEqualTo(false);

        byte[] invalidWorkbook;
        try (var wb = new XSSFWorkbook(); var out = new ByteArrayOutputStream()) {
            var sheet = wb.createSheet("SCENARIOS");
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("titleVi");
            header.createCell(1).setCellValue("aiRoleName");
            header.createCell(2).setCellValue("aiRoleInitialGreeting");
            var row = sheet.createRow(1);
            row.createCell(0).setCellValue("Chỉ có tên");
            wb.write(out);
            invalidWorkbook = out.toByteArray();
        }

        Map<String, Object> report = service.validate(invalidWorkbook, "missing.xlsx");
        assertThat(report.get("valid")).isEqualTo(false);
        assertThat((List<String>) report.get("errors")).anyMatch(err -> err.contains("aiRoleName"));

        assertThatThrownBy(() -> service.importDraft(invalidWorkbook, "missing.xlsx", 42L))
                .isInstanceOf(ContentException.class);
    }
}
