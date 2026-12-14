package com.sep490.backend.modules.auth.seed;

import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tạo sẵn các tài khoản mặc định (admin, người soạn nội dung…) nếu chưa có.
 */
@Component
@RequiredArgsConstructor
public class DefaultAccountSeed {

    private static final String DEFAULT_PASSWORD = "123456";
    private static final List<AccountDefinition> ACCOUNTS = List.of(
            new AccountDefinition(
                    "admin", "admin@holavietnamese.com", "System Administrator", "ADMIN"),
            new AccountDefinition(
                    "content", "content@holavietnamese.com", "Content Creator", "CONTENT_CREATOR"),
            new AccountDefinition(
                    "learner", "learner@holavietnamese.com", "Default Learner", "LEARNER"));

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final ContentStore db;

    @Value("${DEMO_LEARNER_PASSWORD:123456}")
    private String demoPassword;

    /** Chạy tạo tài khoản. */
    @Transactional
    public SeedResult seed() {
        int created = 0;
        int skipped = 0;

        for (AccountDefinition account : ACCOUNTS) {
            if (users.findByUsername(account.username()).isPresent()
                    || users.findByEmail(account.email()).isPresent()) {
                skipped++;
                continue;
            }

            User user = new User();
            user.setUsername(account.username());
            user.setEmail(account.email());
            user.setFullName(account.fullName());
            user.setPasswordHash(passwordEncoder.encode(DEFAULT_PASSWORD));
            user.setRole(account.role());
            user.setStatus("ACTIVE");
            user.setEnabled(true);
            user.setEmailVerified(true);
            users.save(user);
            created++;
        }

        // Provenance is written in the same transaction as the new account. A matching
        // username or email without this row belongs to someone else and is never adopted.
        if (users.findByUsername("learnerdemo").isEmpty()
                && users.findByEmail("learnerdemo@holavietnamese.com").isEmpty()) {
            User demo = new User();
            demo.setUsername("learnerdemo");
            demo.setEmail("learnerdemo@holavietnamese.com");
            demo.setFullName("Demo Learner");
            demo.setPasswordHash(passwordEncoder.encode(demoPassword));
            demo.setRole("LEARNER");
            demo.setStatus("ACTIVE");
            demo.setEnabled(true);
            demo.setEmailVerified(true);
            demo.setLearningEmailEnabled(false);
            demo.setLearningReminderEmailEnabled(false);
            demo.setAchievementEmailEnabled(false);
            demo.setSystemEmailEnabled(false);
            users.saveAndFlush(demo);
            db.update("INSERT INTO demo_learning_seed_state(user_id,status) VALUES(?,'ACCOUNT_CREATED')", demo.getId());
            created++;
        } else {
            skipped++;
        }

        return new SeedResult(created, skipped);
    }

    public record SeedResult(int created, int skipped) {}

    private record AccountDefinition(
            String username, String email, String fullName, String role) {}
}
