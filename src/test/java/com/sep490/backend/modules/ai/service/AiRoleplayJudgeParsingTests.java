package com.sep490.backend.modules.ai.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

class AiRoleplayJudgeParsingTests {

    private static final Set<String> IDS = Set.of("task-1", "task-2", "task-3");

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

    @Test
    void codeFencesAndUnknownIdsAreHandled() {
        String raw = "```json\n{\"results\":[{\"id\":\"task-9\",\"parts\":[{\"part\":\"x\",\"done\":true}]},"
                + "{\"id\":\"task-3\",\"parts\":[{\"part\":\"hỏi giá\",\"done\":\"true\"},{\"part\":\"thanh toán\",\"done\":true}]}]}\n```";
        assertThat(AiRoleplayService.parseJudgedObjectives(raw, IDS)).containsExactly("task-3");
    }

    @Test
    void bareIdArrayOrMissingPartsIsNotTrusted() {
        assertThat(AiRoleplayService.parseJudgedObjectives("[\"task-1\",\"task-2\"]", IDS)).isEmpty();
        assertThat(AiRoleplayService.parseJudgedObjectives("{\"results\":[{\"id\":\"task-1\",\"parts\":[]}]}", IDS)).isEmpty();
        assertThat(AiRoleplayService.parseJudgedObjectives("not json", IDS)).isEmpty();
        assertThat(AiRoleplayService.parseJudgedObjectives(null, IDS)).isEmpty();
    }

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
