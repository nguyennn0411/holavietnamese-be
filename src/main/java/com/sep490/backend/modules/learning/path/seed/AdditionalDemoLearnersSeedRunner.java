package com.sep490.backend.modules.learning.path.seed;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Opt-in fixtures, after the account seed and automatic course package import. */
@Component
@Order(40)
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name="app.demo.additional-seed.enabled", havingValue="true")
public class AdditionalDemoLearnersSeedRunner implements ApplicationRunner {
  private final AdditionalDemoLearnersSeed seed;

  @Override
  public void run(ApplicationArguments args) {
    trySeed("learnerdemo01", seed::seedLearningInProgress);
    trySeed("learnerdemo02", seed::seedB1);
    trySeed("learnerdemo03", seed::seedBeforeFinal);
  }

  private void trySeed(String account, java.util.function.BooleanSupplier action) {
    try {
      if (action.getAsBoolean()) log.info("Additional demo fixture initialized: {}", account);
    } catch (Exception ex) {
      log.error("Additional demo fixture failed for {}; will retry on next startup", account, ex);
    }
  }
}
