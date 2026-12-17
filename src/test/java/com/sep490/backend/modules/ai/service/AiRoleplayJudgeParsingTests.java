package com.sep490.backend.modules.ai.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử parse kết quả AI chấm mục tiêu và gợi ý Roleplay.
 * Loại kiểm thử: Unit Test. Bao gồm mục tiêu nhiều phần,
 * JSON có code fence, ID lạ, dữ liệu thiếu và giới hạn gợi ý.
 */
class AiRoleplayJudgeParsingTests {

    private static final Set<String> IDS = Set.of("task-1", "task-2", "task-3");

    // Trường hợp: Ba mục tiêu có các phần done khác nhau.
    // Mong đợi: Chỉ task-1 với mọi phần done=true được công nhận.
    @Test
    void objectiveCountsOnlyWhenEveryPartIsDone() {
        String raw = """
                {"results":[
                  {"id":"task-2","parts":[{"part":"gọi phở bò","done":true},{"part":"yêu cầu khẩu vị","done":false}]},
                  {"id":"task-3","parts":[{"part":"hỏi giá","done":true},{"part":"thanh toán","done":false}]},
                  {"id":"task-1","parts":[{"part":"chào hỏi","done":true},{"part":"xác nhận chỗ ngồi","done":true}]}
                ]}""";
        assertThat(AiRoleplayService.parseJudgedObjectives(raw, IDS)).containsExactly("task-1");
    }

    // Trường hợp: AI trả JSON trong code fence, có task-9 lạ và task-3 hoàn tất.
    // Mong đợi: Bỏ ID lạ, chấp nhận giá trị done dạng chuỗi true và trả task-3.
    @Test
    void codeFencesAndUnknownIdsAreHandled() {
        String raw = "```json\n{\"results\":[{\"id\":\"task-9\",\"parts\":[{\"part\":\"x\",\"done\":true}]},"
                + "{\"id\":\"task-3\",\"parts\":[{\"part\":\"hỏi giá\",\"done\":\"true\"},{\"part\":\"thanh toán\",\"done\":true}]}]}\n```";
        assertThat(AiRoleplayService.parseJudgedObjectives(raw, IDS)).containsExactly("task-3");
    }

    // Trường hợp: AI trả mảng ID trần, mục tiêu không có phần, JSON sai hoặc null.
    // Mong đợi: Không tin bất kỳ kết quả nào, trả danh sách rỗng.
    @Test
    void bareIdArrayOrMissingPartsIsNotTrusted() {
        assertThat(AiRoleplayService.parseJudgedObjectives("[\"task-1\",\"task-2\"]", IDS)).isEmpty();
        assertThat(AiRoleplayService.parseJudgedObjectives("{\"results\":[{\"id\":\"task-1\",\"parts\":[]}]}", IDS)).isEmpty();
        assertThat(AiRoleplayService.parseJudgedObjectives("not json", IDS)).isEmpty();
        assertThat(AiRoleplayService.parseJudgedObjectives(null, IDS)).isEmpty();
    }

    // Trường hợp: AI trả bốn gợi ý, một rỗng và vượt giới hạn hai gợi ý.
    // Mong đợi: Chỉ giữ hai gợi ý có nội dung đầu tiên; dữ liệu sai cấu trúc trả rỗng.
    @Test
    void suggestionsAreReadAndCappedAtTwo() {
        String raw = "{\"results\":[],\"suggestions\":["
                + "{\"text\":\"Cho cháu bát phở bò, ít hành nhé cô!\",\"meaning\":\"Beef pho, less scallions please!\"},"
                + "{\"text\":\"  \"},"
                + "{\"text\":\"Cháu không ăn cay ạ.\"},"
                + "{\"text\":\"third\",\"meaning\":\"x\"}]}";
        assertThat(AiRoleplayService.parseJudgedSuggestions(raw))
                .extracting(m -> m.get("text"))
                .containsExactly("Cho cháu bát phở bò, ít hành nhé cô!", "Cháu không ăn cay ạ.");
        assertThat(AiRoleplayService.parseJudgedSuggestions("[\"task-1\"]")).isEmpty();
    }
}
