package com.sep490.backend.modules.learning.path.seed;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Explicit local/demo command; never enabled during ordinary startup. */
@Component
@Order(25)
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.demo.reset.enabled", havingValue = "true")
public class DemoLearningProgressResetRunner implements ApplicationRunner {
  private final DemoLearningProgressSeed seed;
  private final Environment environment;

  @Value("${app.demo.reset.confirm:}")
  private String confirmation;

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    String url = environment.getProperty("spring.datasource.url", "");
    boolean localDatabase = url.matches("jdbc:mysql://(127\\.0\\.0\\.1|localhost):[0-9]+/[^?]+.*");
    boolean dedicatedDemoDatabase = environment.acceptsProfiles(Profiles.of("demo"))
        && url.matches("jdbc:mysql://[^/]+/[^/?]*demo[^/?]*(\\?.*)?");
    if (environment.acceptsProfiles(Profiles.of("prod", "production"))
        || !environment.acceptsProfiles(Profiles.of("local", "demo"))
        || !(localDatabase || dedicatedDemoDatabase)
        || !"learnerdemo".equals(confirmation)
        || !environment.getProperty("app.account.seed.enabled", Boolean.class, true)
        || !environment.getProperty("app.course-packages.enabled", Boolean.class, true))
      throw new IllegalStateException("Demo reset requires a local/demo profile, explicit learnerdemo confirmation, account seed and course packages");
    seed.reset();
    if (!seed.seed()) throw new IllegalStateException("Demo reset did not recreate learning progress");
    log.info("Demo learner reset and progress initialization completed");
  }
}
