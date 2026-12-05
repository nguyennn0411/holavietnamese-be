package com.sep490.backend.modules.learning.path.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class LearningPathAssessmentServiceTests {
  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  void identicalQuestionsWithDifferentOptionIdsAndOrderProduceSameDedupKey() throws Exception {
    var optionsA = mapper.readTree("""
        [
          {"id":"opt-a","text":"Xin chào"},
          {"id":"opt-b","text":"Tạm biệt"}
        ]
        """);
    var optionsB = mapper.readTree("""
        [
          {"id":"2","text":"Tạm biệt","textVi":"Tạm biệt","textEn":"Tạm biệt"},
          {"id":"1","text":"Xin chào","textVi":"Xin chào","textEn":"Xin chào"}
        ]
        """);

    String keyA = LearningPathAssessmentService.questionDedupKey(
        "MULTIPLE_CHOICE", "How do you say hello?", null, null, null, optionsA, mapper.nullNode());
    String keyB = LearningPathAssessmentService.questionDedupKey(
        "MULTIPLE_CHOICE", "  how do   you say hello? ", "How do you say hello?", "", "", optionsB, mapper.nullNode());

    assertThat(keyA).isEqualTo(keyB);
  }

  @Test
  void distinctToneOrListeningQuestionsProduceDistinctDedupKeys() throws Exception {
    var toneOptionsA = mapper.readTree("[{\"id\":\"1\",\"text\":\"má\"},{\"id\":\"2\",\"text\":\"mà\"}]");
    var toneOptionsB = mapper.readTree("[{\"id\":\"1\",\"text\":\"má\"},{\"id\":\"2\",\"text\":\"mà\"}]");

    String keyMaSac = LearningPathAssessmentService.questionDedupKey(
        "MULTIPLE_CHOICE", "Choose 'má'", "Chọn từ 'má'", null, null, toneOptionsA, mapper.nullNode());
    String keyMaHuyen = LearningPathAssessmentService.questionDedupKey(
        "MULTIPLE_CHOICE", "Choose 'mà'", "Chọn từ 'mà'", null, null, toneOptionsB, mapper.nullNode());

    assertThat(keyMaSac).isNotEqualTo(keyMaHuyen);

    String listen1 = LearningPathAssessmentService.questionDedupKey(
        "LISTENING", "Listen and choose", "Nghe và chọn", null, "/audio/a.mp3", toneOptionsA, mapper.nullNode());
    String listen2 = LearningPathAssessmentService.questionDedupKey(
        "LISTENING", "Listen and choose", "Nghe và chọn", null, "/audio/b.mp3", toneOptionsA, mapper.nullNode());

    assertThat(listen1).isNotEqualTo(listen2);
  }

  @Test
  void hasDuplicateSnapshotsDetectsBothDuplicateIdsAndDuplicateContent() throws Exception {
    var duplicateByContent = mapper.readTree("""
        [
          {
            "questionId": 10,
            "questionType": "MULTIPLE_CHOICE",
            "prompt": "What does Xin chào mean?",
            "promptVi": "Xin chào nghĩa là gì?",
            "options": [{"id": "a", "text": "Hello"}, {"id": "b", "text": "Bye"}]
          },
          {
            "questionId": 25,
            "questionType": "MULTIPLE_CHOICE",
            "prompt": "What does Xin chào mean?",
            "promptVi": "Xin chào nghĩa là gì?",
            "options": [{"id": "1", "text": "Bye"}, {"id": "2", "text": "Hello"}]
          }
        ]
        """);
    var distinctQuestions = mapper.readTree("""
        [
          {
            "questionId": 10,
            "questionType": "MULTIPLE_CHOICE",
            "prompt": "What does Xin chào mean?",
            "options": [{"id": "a", "text": "Hello"}, {"id": "b", "text": "Bye"}]
          },
          {
            "questionId": 25,
            "questionType": "MULTIPLE_CHOICE",
            "prompt": "What does Cảm ơn mean?",
            "options": [{"id": "1", "text": "Thank you"}, {"id": "2", "text": "Sorry"}]
          }
        ]
        """);

    assertThat(LearningPathAssessmentService.hasDuplicateSnapshots(duplicateByContent)).isTrue();
    assertThat(LearningPathAssessmentService.hasDuplicateSnapshots(distinctQuestions)).isFalse();
  }
}
