package com.sep490.backend.modules.learning.path.seed;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** End the explicitly requested one-shot reset process after all startup runners finish. */
@Component
@Order(1000)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo.reset.enabled", havingValue = "true")
public class DemoResetExitRunner implements ApplicationRunner {
  private final ConfigurableApplicationContext context;

  @Override
  public void run(ApplicationArguments args) {
    context.close();
  }
}
