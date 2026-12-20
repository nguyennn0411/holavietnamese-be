package com.sep490.backend.modules.learning.path.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.path.service.LearningPathService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import com.sep490.backend.modules.vocabulary.service.VocabularyNotebookService;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Guards demo ownership and preserves learner changes after a fixture is complete. */
class AdditionalDemoLearnersSeedTests {
  private ContentStore db;
  private UserRepository users;
  private LearningPathService paths;
  private AdditionalDemoLearnersSeed seed;

  @BeforeEach
  void setUp() {
    db = mock(ContentStore.class);
    users = mock(UserRepository.class);
    paths = mock(LearningPathService.class);
    seed = new AdditionalDemoLearnersSeed(db, users, mock(PasswordEncoder.class), paths,
        mock(DemoLearningProgressSeed.class), mock(VocabularyNotebookService.class), Clock.systemUTC());
  }

  @Test
  void completedFixtureIsNotSeededAgain() {
    when(db.rows(anyString(), eq("learnerdemo02"), eq("learnerdemo02@holavietnamese.com")))
        .thenReturn(List.of(Map.of("id", 22L, "username", "learnerdemo02",
            "email", "learnerdemo02@holavietnamese.com", "role", "LEARNER")));
    when(db.rows(anyString(), eq(22L))).thenReturn(List.of(Map.of("status", "B1_READY")));
    when(db.one(anyString(), eq(22L))).thenReturn(Map.of("status", "B1_READY"));

    assertThat(seed.seedB1()).isFalse();
    verifyNoInteractions(users, paths);
  }

  @Test
  void existingIdentityWithoutProvenanceIsRejected() {
    when(db.rows(anyString(), eq("learnerdemo02"), eq("learnerdemo02@holavietnamese.com")))
        .thenReturn(List.of(Map.of("id", 22L, "username", "learnerdemo02",
            "email", "learnerdemo02@holavietnamese.com", "role", "LEARNER")));
    when(db.rows(anyString(), eq(22L))).thenReturn(List.of());

    assertThatThrownBy(seed::seedB1).isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("no provenance");
    verifyNoInteractions(users, paths);
  }

  @Test
  void mismatchedEmailIsRejectedEvenWhenUsernameMatches() {
    when(db.rows(anyString(), eq("learnerdemo02"), eq("learnerdemo02@holavietnamese.com")))
        .thenReturn(List.of(Map.of("id", 22L, "username", "learnerdemo02",
            "email", "someone@example.com", "role", "LEARNER")));

    assertThatThrownBy(seed::seedB1).isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("collision");
    verifyNoInteractions(users, paths);
  }

  @Test
  void dueReviewAtTwoRepetitionsHasConsistentHistory() {
    Instant now = Instant.parse("2026-12-20T12:00:00Z");
    seed.seedReviewHistory(55L, 2, true, now);
    var writes = mockingDetails(db).getInvocations().stream()
        .filter(call -> "update".equals(call.getMethod().getName())).toList();
    assertThat(writes).hasSize(3);
    var state = writes.getLast().getArguments();
    assertThat(String.valueOf(state[0])).contains("vocabulary_review_states");
    assertThat(state[2]).isEqualTo(2);
    assertThat(((Timestamp) state[7]).toInstant()).isBefore(now);
    assertThat(((Timestamp) writes.get(0).getArguments()[5]).toInstant())
        .isEqualTo(((Timestamp) writes.get(1).getArguments()[4]).toInstant());
  }
}
