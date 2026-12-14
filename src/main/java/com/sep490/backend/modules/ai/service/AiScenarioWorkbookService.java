/**
 * Nhập/xuất kịch bản AI bằng Excel: tạo file mẫu, kiểm tra, nhập thành bản nháp.
 */
package com.sep490.backend.modules.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.modules.ai.entity.AiScenario;
import com.sep490.backend.modules.ai.repository.AiScenarioRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.zip.ZipInputStream;

/**
 * AI Scenario Excel workbook import/export.
 * Mirrors CourseWorkbookService: generates a standard .xlsx template,
 * validates uploaded workbooks, and creates DRAFT AiScenario records.
 */
@Service
@RequiredArgsConstructor
public class AiScenarioWorkbookService {

    private static final String SHEET_SCENARIOS = "SCENARIOS";
    private static final Set<String> VALID_LEVELS = Set.of("A1", "A2", "B1", "B2", "C1", "C2");
    private static final Set<String> VALID_TOPICS = Set.of("dining", "shopping", "travel", "hospitality", "social", "work");
    private static final List<String> DEFAULT_CRITERIA = List.of("Lưu loát", "Vốn từ vựng", "Ngữ pháp", "Sắc thái văn hóa");
    private static final String DEFAULT_THUMBNAIL = "https://images.unsplash.com/photo-1582878826629-29b7ad1cdc43?auto=format&fit=crop&w=800&q=80";
    private static final String DEFAULT_COVER = "https://images.unsplash.com/photo-1582878826629-29b7ad1cdc43?auto=format&fit=crop&w=1200&q=80";

    private static final List<String> COLUMNS = List.of(
            "titleVi",
            "titleEn",
            "level",
            "topic",
            "destination",
            "difficulty",
            "duration",
            "overviewVi",
            "overviewEn",
            "aiRoleName",
            "aiRoleTitle",
            "aiRoleAvatar",
            "aiRoleTone",
            "aiRoleInitialGreeting",
            "learnerRoleTitle",
            "learnerRoleContext",
            "objectives",
            "sampleHints",
            "vocabularyHints",
            "culturalTip",
            "maxTurns",
            "thumbnail",
            "coverImage"
    );

    private final AiScenarioRepository scenarioRepository;
    private final ObjectMapper objectMapper;

    /** Tạo file mẫu. */
    public byte[] template() {
        List<Map<String, String>> sampleRows = new ArrayList<>();
        sampleRows.add(row(
                "Gọi món tại quán Phở Hà Nội",
                "Ordering at a Hanoi Pho Shop",
                "A1",
                "dining",
                "Hà Nội",
                "Dễ",
                "5-10 phút",
                "Bạn bước vào một quán phở gia truyền ở phố cổ Hà Nội vào buổi sáng và muốn gọi một bát phở bò tái chín.",
                "You walk into a traditional pho shop in Hanoi Old Quarter in the morning and want to order a bowl of beef pho.",
                "Cô Lan",
                "Chủ quán phở gia truyền",
                "🍜",
                "Thân thiện, nhiệt tình, nói tiếng Việt rõ ràng vừa phải kiểu Hà Nội.",
                "Chào cháu! Sáng nay cháu ăn phở gì nào? Quán cô có phở tái, chín, nạm gầu đầy đủ nhé.",
                "Khách du lịch / Học viên",
                "Bạn đang đói bụng buổi sáng, muốn gọi 1 bát phở bò, hỏi thêm quẩy hoặc trà đá và thanh toán.",
                "Chào hỏi lịch sự và xác nhận chỗ ngồi|Gọi món phở bò kèm yêu cầu khẩu vị|Hỏi giá và thanh toán",
                "Cháu chào cô, cho cháu một bát phở tái chín nhé ạ.|Cô ơi cho cháu thêm ít quẩy và một cốc trà đá ạ.|Của cháu hết bao nhiêu tiền ạ cô?",
                "phở tái chín|quẩy|trà đá|bao nhiêu tiền",
                "Ở Hà Nội, gọi cô/chú hoặc anh/chị tùy tuổi và thêm 'ạ' cuối câu giúp cuộc trò chuyện tự nhiên, lịch sự.",
                "10",
                DEFAULT_THUMBNAIL,
                DEFAULT_COVER
        ));
        sampleRows.add(row(
                "Mặc cả tại chợ Bến Thành",
                "Bargaining at Ben Thanh Market",
                "A2",
                "shopping",
                "TP. Hồ Chí Minh",
                "Dễ - Trung bình",
                "5-10 phút",
                "Bạn đang chọn mua áo dài hoặc quà lưu niệm tại chợ Bến Thành và muốn hỏi giá, thương lượng mức giá hợp lý.",
                "You are shopping for souvenirs at Ben Thanh Market and want to ask the price and bargain politely.",
                "Chị Mai",
                "Tiểu thương chợ Bến Thành",
                "🛍️",
                "Xởi lởi, vui vẻ, nói giọng miền Nam tự nhiên và hay mời khách xem thêm đồ.",
                "Chào em, em coi thử đồ lưu niệm bên chị đi! Cái túi thêu này đẹp lắm nè, em thích mẫu nào?",
                "Khách mua sắm",
                "Bạn muốn hỏi giá món đồ mình thích, trả giá nhẹ nhàng và quyết định mua.",
                "Hỏi giá sản phẩm muốn mua|Thương lượng mức giá hợp lý một cách lịch sự|Chốt mua và cảm ơn người bán",
                "Chị ơi, cái túi này bao nhiêu tiền vậy chị?|Chị bớt cho em một chút được không ạ?|Dạ vậy em lấy cái này nha chị.",
                "bao nhiêu tiền|bớt chút|mẫu này|cảm ơn",
                "Khi mặc cả ở chợ Việt Nam, giữ nụ cười thân thiện và hỏi nhẹ nhàng sẽ dễ được bớt giá hơn.",
                "10",
                "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=800&q=80",
                "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?auto=format&fit=crop&w=1200&q=80"
        ));
        return writeWorkbook(sampleRows);
    }

    /** Kiểm tra file. */
    public Map<String, Object> validate(byte[] bytes, String filename) {
        return toReport(readWorkbook(bytes, filename));
    }

    /** Nhập thành bản nháp. */
    @Transactional
    public Map<String, Object> importDraft(byte[] bytes, String filename, Long actorId) {
        if (actorId == null) {
            throw ContentException.forbidden("CONTENT_CREATOR_REQUIRED", "Chỉ tài khoản Content Creator mới được import kịch bản AI.");
        }
        ReadResult parsed = readWorkbook(bytes, filename);
        if (!parsed.errors.isEmpty()) {
            throw ContentException.invalid(String.join(" ", parsed.errors));
        }

        List<Map<String, Object>> createdItems = new ArrayList<>();
        String criteriaJson = writeJsonQuietly(DEFAULT_CRITERIA);

        for (Map<String, String> row : parsed.rows) {
            String titleVi = blank(row.get("titleVi"));
            String titleEn = blank(row.get("titleEn"));
            String title = titleVi != null ? titleVi : titleEn;
            String overviewVi = blank(row.get("overviewVi"));
            String overviewEn = blank(row.get("overviewEn"));
            String level = normalizeLevel(row.get("level"));
            String topic = normalizeTopic(row.get("topic"));
            String destination = Optional.ofNullable(blank(row.get("destination"))).orElse("Hà Nội");
            String difficulty = Optional.ofNullable(blank(row.get("difficulty"))).orElse("Dễ");
            String duration = Optional.ofNullable(blank(row.get("duration"))).orElse("5-10 phút");
            String avatar = Optional.ofNullable(blank(row.get("aiRoleAvatar"))).orElse("🤖");
            int maxTurns = parseMaxTurns(row.get("maxTurns"));

            List<String> objectives = parseListField(row.get("objectives"));
            List<String> sampleHints = parseListField(row.get("sampleHints"));
            List<String> vocabHints = parseListField(row.get("vocabularyHints"));

            AiScenario scenario = AiScenario.builder()
                    .id("sc-" + UUID.randomUUID().toString().substring(0, 8))
                    .title(title)
                    .titleVi(titleVi != null ? titleVi : title)
                    .titleEn(titleEn)
                    .level(level)
                    .topic(topic)
                    .destination(destination)
                    .difficulty(difficulty)
                    .duration(duration)
                    .thumbnail(Optional.ofNullable(blank(row.get("thumbnail"))).orElse(DEFAULT_THUMBNAIL))
                    .coverImage(Optional.ofNullable(blank(row.get("coverImage"))).orElse(DEFAULT_COVER))
                    .overview(overviewVi != null ? overviewVi : overviewEn)
                    .overviewVi(overviewVi)
                    .overviewEn(overviewEn)
                    .aiRoleName(row.get("aiRoleName"))
                    .aiRoleTitle(blank(row.get("aiRoleTitle")))
                    .aiRoleAvatar(avatar)
                    .aiRoleTone(blank(row.get("aiRoleTone")))
                    .aiRoleInitialGreeting(row.get("aiRoleInitialGreeting"))
                    .learnerRoleTitle(blank(row.get("learnerRoleTitle")))
                    .learnerRoleContext(blank(row.get("learnerRoleContext")))
                    .objectivesJson(writeJsonQuietly(objectives))
                    .sampleHintsJson(writeJsonQuietly(sampleHints))
                    .vocabularyHintsJson(writeJsonQuietly(vocabHints))
                    .culturalTip(blank(row.get("culturalTip")))
                    .maxTurns(maxTurns)
                    .criteriaJson(criteriaJson)
                    .status("DRAFT")
                    .createdBy(actorId)
                    .build();

            scenarioRepository.save(scenario);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", scenario.getId());
            item.put("title", scenario.getTitle());
            item.put("level", scenario.getLevel());
            item.put("topic", scenario.getTopic());
            item.put("status", scenario.getStatus());
            createdItems.add(item);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("valid", true);
        response.put("importedCount", createdItems.size());
        response.put("scenarioId", createdItems.get(0).get("id"));
        response.put("scenarioTitle", createdItems.get(0).get("title"));
        response.put("scenarios", createdItems);
        return response;
    }

    private record ReadResult(List<Map<String, String>> rows, List<String> errors) {}

    private ReadResult readWorkbook(byte[] bytes, String filename) {
        List<Map<String, String>> rows = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            errors.add("Chỉ hỗ trợ file Excel .xlsx.");
            return new ReadResult(rows, errors);
        }
        if (bytes == null || bytes.length == 0 || bytes.length > 20 * 1024 * 1024) {
            errors.add("File Excel rỗng hoặc vượt giới hạn 20MB.");
            return new ReadResult(rows, errors);
        }

        try {
            try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
                byte[] buffer = new byte[4096];
                int entries = 0;
                long expanded = 0;
                while (zip.getNextEntry() != null) {
                    if (++entries > 2000) throw new IOException("Too many zip entries");
                    int n;
                    while ((n = zip.read(buffer)) != -1) {
                        if ((expanded += n) > 50L * 1024 * 1024) throw new IOException("Expanded size limit exceeded");
                    }
                }
                if (entries == 0) throw new IOException("Empty zip archive");
            }

            try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
                Sheet sheet = workbook.getSheet(SHEET_SCENARIOS);
                if (sheet == null) {
                    errors.add("Thiếu sheet " + SHEET_SCENARIOS + ".");
                    return new ReadResult(rows, errors);
                }
                if (sheet.getLastRowNum() > 500) {
                    errors.add(SHEET_SCENARIOS + ": tối đa 500 dòng.");
                    return new ReadResult(rows, errors);
                }
                Row header = sheet.getRow(0);
                if (header == null) {
                    errors.add(SHEET_SCENARIOS + ": thiếu hàng tiêu đề.");
                    return new ReadResult(rows, errors);
                }

                Map<String, Integer> positions = new HashMap<>();
                for (Cell cell : header) {
                    String name = cellValue(cell).strip();
                    if (!name.isEmpty() && positions.putIfAbsent(name, cell.getColumnIndex()) != null) {
                        errors.add(SHEET_SCENARIOS + ": cột " + name + " bị trùng.");
                    }
                }
                for (String requiredCol : List.of("titleVi", "aiRoleName", "aiRoleInitialGreeting")) {
                    if (!positions.containsKey(requiredCol)) {
                        errors.add(SHEET_SCENARIOS + ": thiếu cột " + requiredCol + ".");
                    }
                }

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row source = sheet.getRow(i);
                    if (source == null) continue;
                    Map<String, String> value = new LinkedHashMap<>();
                    boolean present = false;
                    for (String col : COLUMNS) {
                        Cell cell = positions.containsKey(col) ? source.getCell(positions.get(col)) : null;
                        if (cell != null && (cell.getCellType() == CellType.FORMULA || cell.getCellType() == CellType.ERROR)) {
                            errors.add(SHEET_SCENARIOS + " dòng " + (i + 1) + ": không dùng công thức/lỗi Excel.");
                        }
                        String text = cellValue(cell);
                        if (text.length() > 32767) {
                            errors.add(SHEET_SCENARIOS + " dòng " + (i + 1) + ": ô vượt giới hạn Excel 32767 ký tự.");
                        }
                        value.put(col, text);
                        present |= !text.isBlank();
                    }
                    if (present) {
                        value.put("_row", SHEET_SCENARIOS + " dòng " + (i + 1));
                        validateRow(value, errors);
                        rows.add(value);
                    }
                }
            }
        } catch (Exception ex) {
            errors.add("File Excel không hợp lệ hoặc vượt giới hạn kích thước.");
        }

        if (errors.isEmpty() && rows.isEmpty()) {
            errors.add(SHEET_SCENARIOS + ": cần ít nhất một dòng kịch bản.");
        }
        return new ReadResult(rows, errors);
    }

    private void validateRow(Map<String, String> row, List<String> errors) {
        String rowLabel = row.get("_row");
        if (blank(row.get("titleVi")) == null && blank(row.get("titleEn")) == null) {
            errors.add(rowLabel + ": thiếu titleVi (tên kịch bản tiếng Việt).");
        }
        if (blank(row.get("aiRoleName")) == null) {
            errors.add(rowLabel + ": thiếu aiRoleName (tên nhân vật AI).");
        }
        if (blank(row.get("aiRoleInitialGreeting")) == null) {
            errors.add(rowLabel + ": thiếu aiRoleInitialGreeting (câu chào mở đầu của AI).");
        }

        String level = blank(row.get("level"));
        if (level != null && !VALID_LEVELS.contains(level.toUpperCase(Locale.ROOT))) {
            errors.add(rowLabel + ": level phải thuộc A1, A2, B1, B2, C1, C2.");
        }

        String topic = blank(row.get("topic"));
        if (topic != null && !VALID_TOPICS.contains(topic.toLowerCase(Locale.ROOT))) {
            errors.add(rowLabel + ": topic phải thuộc dining, shopping, travel, hospitality, social, work.");
        }

        String maxTurns = blank(row.get("maxTurns"));
        if (maxTurns != null) {
            try {
                int parsed = Integer.parseInt(maxTurns);
                if (parsed < 1 || parsed > 50) {
                    errors.add(rowLabel + ": maxTurns phải từ 1 đến 50.");
                }
            } catch (NumberFormatException ex) {
                errors.add(rowLabel + ": maxTurns phải là số nguyên từ 1 đến 50.");
            }
        }

        validateListField(row.get("objectives"), "objectives", rowLabel, errors);
        validateListField(row.get("sampleHints"), "sampleHints", rowLabel, errors);
        validateListField(row.get("vocabularyHints"), "vocabularyHints", rowLabel, errors);
    }

    private void validateListField(String raw, String fieldName, String rowLabel, List<String> errors) {
        if (raw == null || raw.isBlank()) return;
        String trimmed = raw.strip();
        if (trimmed.startsWith("[")) {
            try {
                JsonNode node = objectMapper.readTree(trimmed);
                if (!node.isArray()) {
                    errors.add(rowLabel + ": " + fieldName + " phải là mảng JSON hoặc phân tách bằng dấu | / xuống dòng.");
                }
            } catch (Exception ex) {
                errors.add(rowLabel + ": " + fieldName + " có JSON không hợp lệ.");
            }
        }
    }

    private List<String> parseListField(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        String trimmed = raw.strip();
        if (trimmed.startsWith("[")) {
            try {
                JsonNode node = objectMapper.readTree(trimmed);
                List<String> out = new ArrayList<>();
                if (node.isArray()) {
                    for (JsonNode item : node) {
                        String text = item.isTextual() ? item.asText() : item.path("label").asText("");
                        if (!text.isBlank()) out.add(text.strip());
                    }
                }
                return out;
            } catch (Exception ignored) {
                return List.of();
            }
        }
        String[] parts = trimmed.split("[|\\r\\n;]+");
        List<String> out = new ArrayList<>();
        for (String part : parts) {
            String s = part.strip();
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    private Map<String, Object> toReport(ReadResult parsed) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("scenarios", parsed.rows.size());
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("valid", parsed.errors.isEmpty());
        report.put("errors", parsed.errors);
        report.put("summary", summary);
        return report;
    }

    private byte[] writeWorkbook(List<Map<String, String>> rows) {
        try (var workbook = new XSSFWorkbook(); var out = new ByteArrayOutputStream()) {
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Sheet guide = workbook.createSheet("HUONG_DAN");
            String[] lines = {
                    "MẪU IMPORT KỊCH BẢN AI ROLEPLAY – mỗi dòng trong sheet SCENARIOS tạo một kịch bản NHÁP (DRAFT).",
                    "Giữ nguyên tên cột ở dòng 1 của sheet SCENARIOS. Có thể thêm nhiều dòng để import hàng loạt.",
                    "Cột bắt buộc: titleVi (hoặc titleEn), aiRoleName (tên nhân vật AI), aiRoleInitialGreeting (câu chào mở đầu).",
                    "level hợp lệ: A1, A2, B1, B2, C1, C2 (mặc định A1).",
                    "topic hợp lệ: dining, shopping, travel, hospitality, social, work (mặc định dining).",
                    "objectives, sampleHints, vocabularyHints: ngăn cách các mục bằng dấu | hoặc xuống dòng (hoặc mảng JSON).",
                    "maxTurns: số lượt hội thoại tối đa từ 1 đến 50 (mặc định 10).",
                    "Sau khi import, kịch bản lưu ở trạng thái DRAFT để bạn kiểm tra, thử nghiệm giả lập và gửi Admin duyệt."
            };
            for (int i = 0; i < lines.length; i++) {
                guide.createRow(i).createCell(0).setCellValue(lines[i]);
            }
            guide.setColumnWidth(0, 110 * 256);

            Sheet sheet = workbook.createSheet(SHEET_SCENARIOS);
            Row header = sheet.createRow(0);
            for (int i = 0; i < COLUMNS.size(); i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(COLUMNS.get(i));
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, Math.min(48, Math.max(18, COLUMNS.get(i).length() + 6)) * 256);
            }
            sheet.createFreezePane(0, 1);
            sheet.setAutoFilter(new CellRangeAddress(0, Math.max(1, rows.size()), 0, COLUMNS.size() - 1));

            int rowIndex = 1;
            for (Map<String, String> values : rows) {
                Row dest = sheet.createRow(rowIndex++);
                for (int i = 0; i < COLUMNS.size(); i++) {
                    dest.createCell(i).setCellValue(values.getOrDefault(COLUMNS.get(i), ""));
                }
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot create AI scenario workbook", ex);
        }
    }

    private Map<String, String> row(String... values) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < COLUMNS.size(); i++) {
            map.put(COLUMNS.get(i), i < values.length && values[i] != null ? values[i] : "");
        }
        return map;
    }

    private String writeJsonQuietly(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            return "[]";
        }
    }

    private static String normalizeLevel(String raw) {
        String s = blank(raw);
        return s == null ? "A1" : s.toUpperCase(Locale.ROOT);
    }

    private static String normalizeTopic(String raw) {
        String s = blank(raw);
        return s == null ? "dining" : s.toLowerCase(Locale.ROOT);
    }

    private static int parseMaxTurns(String raw) {
        String s = blank(raw);
        return s == null ? 10 : Integer.parseInt(s);
    }

    private static String blank(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static String cellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().strip();
            case NUMERIC -> BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }
}
