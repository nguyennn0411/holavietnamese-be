package com.sep490.backend.modules.culture.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.audit.AuditLogPort;
import com.sep490.backend.common.exception.ContentException;
import com.sep490.backend.modules.culture.entity.CultureArticle;
import com.sep490.backend.modules.culture.entity.CultureCategory;
import com.sep490.backend.modules.culture.repository.CultureArticleRepository;
import com.sep490.backend.modules.culture.repository.CultureCategoryRepository;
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
 * Culture article Excel workbook import, mirroring AiScenarioWorkbookService:
 * a standard .xlsx template, validation of uploaded workbooks, and creation of DRAFT articles
 * owned by the importing Content Creator.
 */
@Service
@RequiredArgsConstructor
public class CultureArticleWorkbookService {

    private static final String SHEET_ARTICLES = "ARTICLES";
    private static final Set<String> VALID_LEVELS = Set.of("A1", "A2", "B1", "B2", "C1", "C2");
    private static final Set<String> VALID_TOPICS = Set.of(
            "FOOD", "TRAVEL", "DAILY_LIFE", "WORK", "FAMILY", "CULTURE", "HISTORY", "EDUCATION", "TRANSPORTATION", "SHOPPING");
    private static final Set<String> VALID_REGIONS = Set.of("Toàn quốc", "Miền Bắc", "Miền Trung", "Miền Nam");
    private static final String DEFAULT_COVER =
            "https://images.unsplash.com/photo-1509042239860-f550ce710b93?auto=format&fit=crop&w=1200&q=80";

    private static final List<String> COLUMNS = List.of(
            "titleVi",
            "titleEn",
            "subtitleVi",
            "subtitleEn",
            "summaryVi",
            "summaryEn",
            "contentVi",
            "contentEn",
            "category",
            "region",
            "destination",
            "recommendedLevel",
            "topic",
            "author",
            "authorRole",
            "readTime",
            "coverImage",
            "usefulPhrases"
    );

    private final CultureArticleRepository articleRepository;
    private final CultureCategoryRepository categoryRepository;
    private final ObjectMapper objectMapper;
    private final AuditLogPort auditLog;

    /** Tạo file mẫu. */
    public byte[] template() {
        List<Map<String, String>> sampleRows = new ArrayList<>();
        sampleRows.add(row(
                "Cà phê phin – nhịp sống chậm của người Việt",
                "Phin coffee – the slow rhythm of Vietnamese life",
                "Vì sao người Việt kiên nhẫn chờ từng giọt cà phê?",
                "Why do Vietnamese people wait patiently for every drop?",
                "Cà phê phin là thói quen buổi sáng quen thuộc, gắn với những câu chuyện vỉa hè.",
                "Phin coffee is a familiar morning habit tied to sidewalk conversations.",
                "Mỗi buổi sáng, nhiều người Việt ngồi ở quán cà phê vỉa hè, gọi một ly cà phê sữa đá và chờ phin nhỏ giọt.\nĐây là lúc họ trò chuyện với bạn bè, đọc báo hoặc ngắm phố phường.",
                "Every morning many Vietnamese sit at sidewalk cafés, order an iced milk coffee and wait for the phin to drip.\nIt is a time to chat with friends, read the news or watch the street.",
                "culinary",
                "Toàn quốc",
                "Hà Nội",
                "A2",
                "FOOD",
                "Biên tập viên Hola",
                "Chuyên gia văn hóa ẩm thực",
                "5 phút đọc",
                DEFAULT_COVER,
                "cà phê sữa đá ~ kà-phê sữa đá ~ iced milk coffee | quán vỉa hè ~ quán vỉa hè ~ sidewalk café"
        ));
        sampleRows.add(row(
                "Lì xì ngày Tết",
                "Lucky money at Tet",
                "Phong bao đỏ và lời chúc đầu năm",
                "Red envelopes and New Year wishes",
                "Lì xì là phong tục tặng tiền mừng tuổi trong dịp Tết Nguyên Đán.",
                "Li xi is the custom of giving lucky money during the Lunar New Year.",
                "Vào sáng mùng Một Tết, người lớn tặng trẻ em phong bao lì xì màu đỏ kèm lời chúc hay ăn chóng lớn.\nNgười nhận nên dùng hai tay và nói lời cảm ơn.",
                "On the first morning of Tet, adults give children red envelopes with wishes to grow up healthy.\nReceive it with both hands and say thank you.",
                "tradition",
                "Toàn quốc",
                "Toàn quốc",
                "A1",
                "CULTURE",
                "Biên tập viên Hola",
                "Biên tập viên văn hóa",
                "4 phút đọc",
                "",
                "lì xì ~ lì xì ~ lucky money | chúc mừng năm mới ~ chúc mừng năm mới ~ happy new year"
        ));
        return writeWorkbook(sampleRows);
    }

    /** Kiểm tra file. */
    public Map<String, Object> validate(byte[] bytes, String filename) {
        ReadResult parsed = readWorkbook(bytes, filename);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("articles", parsed.rows.size());
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("valid", parsed.errors.isEmpty());
        report.put("errors", parsed.errors);
        report.put("summary", summary);
        return report;
    }

    /** Nhập thành bản nháp. */
    @Transactional
    public Map<String, Object> importDraft(byte[] bytes, String filename, Long actorId) {
        if (actorId == null) {
            throw ContentException.forbidden("CONTENT_CREATOR_REQUIRED", "Chỉ tài khoản Content Creator mới được import bài viết văn hóa.");
        }
        ReadResult parsed = readWorkbook(bytes, filename);
        if (!parsed.errors.isEmpty()) {
            throw ContentException.invalid(String.join(" ", parsed.errors));
        }

        List<Map<String, Object>> createdItems = new ArrayList<>();
        for (Map<String, String> row : parsed.rows) {
            String titleVi = blank(row.get("titleVi"));
            String titleEn = blank(row.get("titleEn"));
            String title = titleVi != null ? titleVi : titleEn;
            String contentVi = blank(row.get("contentVi"));
            String contentEn = blank(row.get("contentEn"));
            CultureCategory category = resolveCategory(blank(row.get("category")));
            String level = blank(row.get("recommendedLevel"));
            String topic = blank(row.get("topic"));

            CultureArticle article = CultureArticle.builder()
                    .id("culture-" + UUID.randomUUID().toString().substring(0, 8))
                    .title(title)
                    .titleVi(titleVi != null ? titleVi : title)
                    .titleEn(titleEn != null ? titleEn : title)
                    .subtitle(firstNonBlank(row.get("subtitleVi"), row.get("subtitleEn")))
                    .subtitleVi(blank(row.get("subtitleVi")))
                    .subtitleEn(blank(row.get("subtitleEn")))
                    .summary(firstNonBlank(row.get("summaryVi"), row.get("summaryEn")))
                    .summaryVi(blank(row.get("summaryVi")))
                    .summaryEn(blank(row.get("summaryEn")))
                    .content(contentVi != null ? contentVi : contentEn)
                    .contentVi(contentVi != null ? contentVi : contentEn)
                    .contentEn(contentEn)
                    .category(category)
                    .categoryName(category != null ? category.getName() : blank(row.get("category")))
                    .region(Optional.ofNullable(blank(row.get("region"))).orElse("Toàn quốc"))
                    .destination(Optional.ofNullable(blank(row.get("destination"))).orElse("Toàn quốc"))
                    .destinationId("all")
                    .author(Optional.ofNullable(blank(row.get("author"))).orElse("Biên tập viên Hola"))
                    .authorRole(blank(row.get("authorRole")))
                    .readTime(Optional.ofNullable(blank(row.get("readTime"))).orElse("5 phút đọc"))
                    .readTimeVi(Optional.ofNullable(blank(row.get("readTime"))).orElse("5 phút đọc"))
                    .readTimeEn("5 min read")
                    .coverImage(Optional.ofNullable(blank(row.get("coverImage"))).orElse(DEFAULT_COVER))
                    .recommendedLevel(level != null ? level.toUpperCase(Locale.ROOT) : null)
                    .topic(topic != null ? topic.toUpperCase(Locale.ROOT) : null)
                    .usefulPhrasesJson(writeJsonQuietly(parsePhrases(row.get("usefulPhrases"))))
                    .relatedArticleIdsJson("[]")
                    .status("DRAFT")
                    .isFeatured(false)
                    .views(0L)
                    .createdBy(actorId)
                    .build();
            articleRepository.save(article);
            auditLog.record("IMPORT_CULTURE_ARTICLE", "/api/content/culture/articles/" + article.getId(), "status=DRAFT", null);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", article.getId());
            item.put("title", article.getTitleVi());
            item.put("recommendedLevel", article.getRecommendedLevel());
            item.put("topic", article.getTopic());
            item.put("status", article.getStatus());
            createdItems.add(item);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("valid", true);
        response.put("importedCount", createdItems.size());
        response.put("articles", createdItems);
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
            // Zip-bomb guard before handing the bytes to POI.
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
                Sheet sheet = workbook.getSheet(SHEET_ARTICLES);
                if (sheet == null) {
                    errors.add("Thiếu sheet " + SHEET_ARTICLES + ".");
                    return new ReadResult(rows, errors);
                }
                if (sheet.getLastRowNum() > 500) {
                    errors.add(SHEET_ARTICLES + ": tối đa 500 dòng.");
                    return new ReadResult(rows, errors);
                }
                Row header = sheet.getRow(0);
                if (header == null) {
                    errors.add(SHEET_ARTICLES + ": thiếu hàng tiêu đề.");
                    return new ReadResult(rows, errors);
                }

                Map<String, Integer> positions = new HashMap<>();
                for (Cell cell : header) {
                    String name = cellValue(cell).strip();
                    if (!name.isEmpty() && positions.putIfAbsent(name, cell.getColumnIndex()) != null) {
                        errors.add(SHEET_ARTICLES + ": cột " + name + " bị trùng.");
                    }
                }
                for (String requiredCol : List.of("titleVi", "contentVi")) {
                    if (!positions.containsKey(requiredCol)) {
                        errors.add(SHEET_ARTICLES + ": thiếu cột " + requiredCol + ".");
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
                            errors.add(SHEET_ARTICLES + " dòng " + (i + 1) + ": không dùng công thức/lỗi Excel.");
                        }
                        String text = cellValue(cell);
                        value.put(col, text);
                        present |= !text.isBlank();
                    }
                    if (present) {
                        value.put("_row", SHEET_ARTICLES + " dòng " + (i + 1));
                        validateRow(value, errors);
                        rows.add(value);
                    }
                }
            }
        } catch (Exception ex) {
            errors.add("File Excel không hợp lệ hoặc vượt giới hạn kích thước.");
        }

        if (errors.isEmpty() && rows.isEmpty()) {
            errors.add(SHEET_ARTICLES + ": cần ít nhất một dòng bài viết.");
        }
        return new ReadResult(rows, errors);
    }

    private void validateRow(Map<String, String> row, List<String> errors) {
        String rowLabel = row.get("_row");
        if (blank(row.get("titleVi")) == null && blank(row.get("titleEn")) == null) {
            errors.add(rowLabel + ": thiếu titleVi (tiêu đề tiếng Việt).");
        }
        if (blank(row.get("contentVi")) == null && blank(row.get("contentEn")) == null) {
            errors.add(rowLabel + ": thiếu contentVi (nội dung bài viết).");
        }
        String title = firstNonBlank(row.get("titleVi"), row.get("titleEn"));
        if (title != null && title.length() > 500) {
            errors.add(rowLabel + ": tiêu đề tối đa 500 ký tự.");
        }

        String level = blank(row.get("recommendedLevel"));
        if (level != null && !VALID_LEVELS.contains(level.toUpperCase(Locale.ROOT))) {
            errors.add(rowLabel + ": recommendedLevel phải thuộc A1, A2, B1, B2, C1, C2.");
        }
        String topic = blank(row.get("topic"));
        if (topic != null && !VALID_TOPICS.contains(topic.toUpperCase(Locale.ROOT))) {
            errors.add(rowLabel + ": topic phải thuộc " + String.join(", ", new TreeSet<>(VALID_TOPICS)) + ".");
        }
        String region = blank(row.get("region"));
        if (region != null && !VALID_REGIONS.contains(region)) {
            errors.add(rowLabel + ": region phải là Toàn quốc, Miền Bắc, Miền Trung hoặc Miền Nam.");
        }
        String category = blank(row.get("category"));
        if (category != null && resolveCategory(category) == null) {
            errors.add(rowLabel + ": không tìm thấy danh mục \"" + category + "\" (dùng id, slug hoặc tên danh mục đã có).");
        }
    }

    private CultureCategory resolveCategory(String raw) {
        if (raw == null) return null;
        return categoryRepository.findById(raw)
                .or(() -> categoryRepository.findBySlug(raw))
                .or(() -> categoryRepository.findAll().stream()
                        .filter(c -> raw.equalsIgnoreCase(c.getName())
                                || raw.equalsIgnoreCase(c.getNameVi())
                                || raw.equalsIgnoreCase(c.getNameEn()))
                        .findFirst())
                .orElse(null);
    }

    /** "word ~ pronunciation ~ meaning ~ context" items separated by "|" or new lines. */
    private static List<Map<String, String>> parsePhrases(String raw) {
        List<Map<String, String>> out = new ArrayList<>();
        if (raw == null || raw.isBlank()) return out;
        for (String item : raw.split("[|\\r\\n]+")) {
            String[] parts = item.split("~", -1);
            String word = parts[0].strip();
            if (word.isEmpty()) continue;
            Map<String, String> phrase = new LinkedHashMap<>();
            phrase.put("word", word);
            phrase.put("pronunciation", parts.length > 1 ? parts[1].strip() : "");
            phrase.put("meaning", parts.length > 2 ? parts[2].strip() : "");
            phrase.put("context", parts.length > 3 ? parts[3].strip() : "");
            out.add(phrase);
        }
        return out;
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
                    "MẪU IMPORT BÀI VIẾT VĂN HÓA – mỗi dòng trong sheet ARTICLES tạo một bài viết NHÁP (DRAFT).",
                    "Giữ nguyên tên cột ở dòng 1 của sheet ARTICLES. Có thể thêm nhiều dòng để import hàng loạt.",
                    "Cột bắt buộc: titleVi (tiêu đề) và contentVi (nội dung). Xuống dòng trong ô để tách đoạn văn.",
                    "category: id, slug hoặc tên danh mục văn hóa đã có (ví dụ culinary, tradition, daily-life, art, travel-spots, etiquette).",
                    "region hợp lệ: Toàn quốc, Miền Bắc, Miền Trung, Miền Nam (mặc định Toàn quốc).",
                    "recommendedLevel: A1, A2, B1, B2, C1, C2. topic: " + String.join(", ", new TreeSet<>(VALID_TOPICS)) + ".",
                    "recommendedLevel và topic có thể để trống khi import, nhưng bắt buộc trước khi gửi Admin duyệt.",
                    "usefulPhrases: mỗi cụm từ dạng 'từ ~ phiên âm ~ nghĩa ~ ngữ cảnh', các cụm cách nhau bằng dấu | hoặc xuống dòng.",
                    "Sau khi import, bài viết lưu ở trạng thái DRAFT để bạn kiểm tra, xem trước và gửi Admin duyệt."
            };
            for (int i = 0; i < lines.length; i++) {
                guide.createRow(i).createCell(0).setCellValue(lines[i]);
            }
            guide.setColumnWidth(0, 120 * 256);

            Sheet sheet = workbook.createSheet(SHEET_ARTICLES);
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
            throw new IllegalStateException("Cannot create culture article workbook", ex);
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

    private static String firstNonBlank(String a, String b) {
        String first = blank(a);
        return first != null ? first : blank(b);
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
