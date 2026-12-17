package com.sep490.backend.modules.auth.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Kiểm thử tạo bốn tài khoản mặc định và nguồn gốc tài khoản demo.
 * Loại kiểm thử: Unit Test với repository, ContentStore và mã hóa giả lập.
 * Bao gồm tạo mới, giữ tài khoản đã có và không nhận nhầm email demo.
 */
@ExtendWith(MockitoExtension.class)
class DefaultAccountSeedTests {

    @Mock UserRepository users;
    @Mock PasswordEncoder passwordEncoder;
    @Mock ContentStore db;

    // Trường hợp: Chưa có tài khoản mặc định, tạo admin, content, learner và learnerdemo.
    // Mong đợi: Ba tài khoản lưu thường, demo ID 42 lưu/flush và ghi provenance;
    // SeedResult ghi bốn mục mới, không có mục bỏ qua.
    @Test
    void createsFourAccountsAndRecordsDemoProvenance() {
        when(passwordEncoder.encode("123456")).thenReturn("bcrypt-hash");
        when(users.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User demo = invocation.getArgument(0);
            demo.setId(42L);
            return demo;
        });
        var seed = new DefaultAccountSeed(users, passwordEncoder, db);
        ReflectionTestUtils.setField(seed, "demoPassword", "123456");

        var result = seed.seed();

        var accounts = ArgumentCaptor.forClass(User.class);
        verify(users, times(3)).save(accounts.capture());
        assertThat(accounts.getAllValues())
                .extracting(User::getUsername, User::getEmail, User::getRole)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(
                                "admin", "admin@holavietnamese.com", "ADMIN"),
                        org.assertj.core.groups.Tuple.tuple(
                                "content", "content@holavietnamese.com", "CONTENT_CREATOR"),
                        org.assertj.core.groups.Tuple.tuple(
                                "learner", "learner@holavietnamese.com", "LEARNER"));
        assertThat(accounts.getAllValues())
                .allSatisfy(account -> {
                    assertThat(account.getPasswordHash()).isEqualTo("bcrypt-hash");
                    assertThat(account.getStatus()).isEqualTo("ACTIVE");
                    assertThat(account.isEnabled()).isTrue();
                    assertThat(account.getEmailVerified()).isTrue();
                });
        var demo = ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(demo.capture());
        assertThat(demo.getValue().getId()).isEqualTo(42L);
        assertThat(demo.getValue().getUsername()).isEqualTo("learnerdemo");
        assertThat(demo.getValue().getEmail()).isEqualTo("learnerdemo@holavietnamese.com");
        assertThat(demo.getValue().getFullName()).isEqualTo("Demo Learner");
        assertThat(demo.getValue().getRole()).isEqualTo("LEARNER");
        assertThat(demo.getValue().getPasswordHash()).isEqualTo("bcrypt-hash");
        assertThat(demo.getValue().getStatus()).isEqualTo("ACTIVE");
        assertThat(demo.getValue().isEnabled()).isTrue();
        assertThat(demo.getValue().getEmailVerified()).isTrue();
        assertThat(demo.getValue().getOnboardingCompleted()).isFalse();
        verify(db).update("INSERT INTO demo_learning_seed_state(user_id,status) VALUES(?,'ACCOUNT_CREATED')", 42L);
        assertThat(result).isEqualTo(new DefaultAccountSeed.SeedResult(4, 0));
    }

    // Trường hợp: Cả bốn username mặc định đã tồn tại.
    // Mong đợi: Không lưu, không mã hóa lại hoặc ghi provenance; SeedResult bỏ qua bốn.
    @Test
    void skipsExistingAccountsWithoutChangingThem() {
        when(users.findByUsername("admin")).thenReturn(Optional.of(new User()));
        when(users.findByUsername("content")).thenReturn(Optional.of(new User()));
        when(users.findByUsername("learner")).thenReturn(Optional.of(new User()));
        when(users.findByUsername("learnerdemo")).thenReturn(Optional.of(new User()));
        var seed = new DefaultAccountSeed(users, passwordEncoder, db);
        ReflectionTestUtils.setField(seed, "demoPassword", "123456");

        var result = seed.seed();

        verify(users, never()).save(any());
        verify(users, never()).saveAndFlush(any());
        verify(db, never()).update(any(), any());
        verify(passwordEncoder, never()).encode(any());
        assertThat(result).isEqualTo(new DefaultAccountSeed.SeedResult(0, 4));
    }

    // Trường hợp: Email learnerdemo đã thuộc một tài khoản trước khi seed.
    // Mong đợi: Chỉ tạo ba tài khoản thường, không nhận tài khoản đó làm demo
    // và không ghi provenance giả.
    @Test
    void doesNotAdoptAnExistingDemoEmail() {
        when(users.findByEmail(any())).thenAnswer(invocation ->
                "learnerdemo@holavietnamese.com".equals(invocation.getArgument(0))
                        ? Optional.of(new User()) : Optional.empty());
        when(passwordEncoder.encode("123456")).thenReturn("bcrypt-hash");
        var seed = new DefaultAccountSeed(users, passwordEncoder, db);
        ReflectionTestUtils.setField(seed, "demoPassword", "123456");

        assertThat(seed.seed()).isEqualTo(new DefaultAccountSeed.SeedResult(3, 1));

        verify(users, times(3)).save(any(User.class));
        verify(users, never()).saveAndFlush(any());
        verify(db, never()).update(any(), any());
    }
}
