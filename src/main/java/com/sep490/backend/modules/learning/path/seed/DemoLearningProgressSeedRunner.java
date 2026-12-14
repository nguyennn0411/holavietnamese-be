package com.sep490.backend.modules.learning.path.seed;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Chạy tạo tiến độ mẫu khi khởi động (nếu bật).
 */
@Component
@Order(30)
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name="app.account.seed.enabled", havingValue="true", matchIfMissing=true)
public class DemoLearningProgressSeedRunner implements ApplicationRunner {
  private final DemoLearningProgressSeed seed;

  @Override
  public void run(ApplicationArguments args) {
    try {
      if (seed.seed()) log.info("Demo learner progress initialized");
    } catch (Exception ex) {
      // The seed is one transaction. A later startup can retry after content is available.
      log.error("Demo learner progress seed failed; it will retry on the next startup", ex);
    }
  }
}
