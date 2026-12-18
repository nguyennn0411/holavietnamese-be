package com.sep490.backend.modules.learning.path.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử nhận diện câu hỏi trùng trong đánh giá Learning Path.
 * Loại kiểm thử: Unit Test với JSON snapshot.
 * Bao gồm khác ID/thứ tự lựa chọn, khác thanh điệu hoặc audio và phát hiện trùng nội dung.
 */
class LearningPathAssessmentServiceTests {
  private final ObjectMapper mapper = new ObjectMapper();

  // Trường hợp: Hai câu cùng nội dung nhưng ID/thứ tự option khác và prompt khác khoảng trắng.
  // Mong đợi: Sinh cùng khóa khử trùng.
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

  // Trường hợp: Hai câu phân biệt má/mà hoặc cùng câu nghe dùng hai file audio khác.
  // Mong đợi: Khóa khử trùng khác nhau để giữ cả hai câu.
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

  // Trường hợp: Snapshot có hai ID khác nhưng cùng nội dung, so với hai câu khác nghĩa.
  // Mong đợi: Chỉ danh sách đầu được phát hiện trùng.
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
