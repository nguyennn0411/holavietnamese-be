package com.sep490.backend.modules.learning.path.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sep490.backend.modules.learning.authoring.service.ActivityService;
import com.sep490.backend.modules.learning.path.service.LearningPathService;
import com.sep490.backend.modules.learning.quiz.service.QuestionScoring;
import com.sep490.backend.modules.learning.quiz.service.QuizService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử seed tài khoản learnerdemo: lộ trình A1 đã học xong, chưa làm bài kiểm tra lên cấp.
 * Loại kiểm thử: Unit Test với ContentStore và các dịch vụ học tập giả lập.
 */
class DemoLearningProgressSeedTests {
  private ContentStore db;
  private LearningPathService paths;
  private DemoLearningProgressSeed seed;

  @BeforeEach
  void setUp() {
    db = mock(ContentStore.class);
    paths = mock(LearningPathService.class);
    seed = new DemoLearningProgressSeed(db, paths, mock(ActivityService.class), mock(QuizService.class),
        mock(QuestionScoring.class));
  }

  // Trường hợp: Tài khoản demo đã được dựng theo trạng thái A1 sẵn sàng lên cấp.
  // Mong đợi: Không dựng lại, giữ nguyên những gì người dùng demo đã làm sau đó.
  @Test
  void anAlreadyBuiltAccountIsLeftAlone() {
    when(db.rows(contains("FROM demo_learning_seed_state"))).thenReturn(List.of(
        Map.of("userId", 42L, "status", DemoLearningProgressSeed.READY_FOR_LEVEL_UP)));

    assertThat(seed.seed()).isFalse();
    verifyNoInteractions(paths);
    verify(db, never()).update(anyString(), org.mockito.ArgumentMatchers.<Object>any());
  }

  // Trường hợp: Có tài khoản learnerdemo nhưng không có dòng nguồn gốc demo.
  // Mong đợi: Từ chối, không đụng tới dữ liệu của tài khoản đó.
  @Test
  void aLearnerdemoWithoutProvenanceIsNeverTouched() {
    when(db.rows(contains("FROM demo_learning_seed_state"))).thenReturn(List.of());
    when(db.count(contains("FROM users WHERE username='learnerdemo'"))).thenReturn(1L);

    assertThatThrownBy(() -> seed.seed()).isInstanceOf(IllegalStateException.class);
    verifyNoInteractions(paths);
  }

  // Trường hợp: Tài khoản demo đang ở fixture cũ (COMPLETE) nhưng chưa có khóa A1 nào được xuất bản.
  // Mong đợi: Báo lỗi để cả giao dịch rollback, không áp dụng lộ trình rỗng.
  @Test
  void anOldFixtureWithoutA1CoursesFailsInsteadOfApplyingAnEmptyPath() {
    when(db.rows(contains("FROM demo_learning_seed_state"))).thenReturn(List.of(
        Map.of("userId", 42L, "status", "COMPLETE")));
    when(paths.recommendation(42L)).thenReturn(Map.of("courses", List.of()));

    assertThatThrownBy(() -> seed.seed()).hasMessageContaining("No published A1 courses");
    verify(paths, never()).apply(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.<List<Long>>any());
  }
}
