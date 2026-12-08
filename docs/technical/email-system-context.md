# HolaVietnamese Email System Technical Context

## 1. Architecture & Stack
- **Backend**: Spring Boot 3.5.5, Java 21, MySQL 8.4 + TiDB Cloud compatibility, Flyway (`V66__add_user_email_preferences.sql`, `V67__create_email_outbox.sql`), JPA + `JdbcTemplate`/`ContentStore`.
- **Frontend**: React 19, Vite, Tailwind CSS (`src/config/support.js`, `SettingsPage.jsx`, `EmailNotificationPreferencesCard.jsx`, `AppFooter.jsx`, `AuthFooter.jsx`).
- **SMTP & Rendering**: `JavaMailSender` + `MimeMessageHelper` (UTF-8, `multipart/alternative` HTML + plain-text fallback). Modular classpath HTML templates under `src/main/resources/templates/email/` rendered by `EmailTemplateRenderer` with HTML escaping, header CRLF sanitization, safe link resolution (`EmailLinkResolver`), official support email `support@holavietnamese.online`, and `Reply-To` on interactive notifications while preserving SMTP `From` (`MAIL_USERNAME`).
- **Module Boundary Constraint (`ArchitectureStructureTests`)**: `common` cannot depend on `modules.*`; feature dependencies stay acyclic. Shared email contracts (`NotificationEventCode`, `EmailCategory`, `EmailNotificationPolicy`, `EmailOutboxPort`, `DueVocabularyLookupPort`) live in `com.sep490.backend.common.notification`.

## 2. Core Services, Outbox & Schedulers
- **Direct Auth OTP**: `EmailService.sendRegistrationVerificationOtp`, `sendPasswordResetOtp` run synchronously inside `AuthenticationService` / `UserService` (never queued silently, never logged, dev OTP hidden in prod).
- **Policy & Orchestration**: `NotificationService` separates `isInAppEligible` from `isEmailEligible`, deduplicates via both `notifications.event_key` and `email_outbox.idempotency_key`, and enqueues emails exclusively through `EmailOutboxPort` (no double direct `afterCommit` SMTP send).
- **Async Outbox & Retry**: `EmailOutboxService` + `EmailOutboxWorker` claim pending rows with short DB lease locks (`lock_owner`, `locked_until`), recover expired locks, run SMTP outside DB transactions, re-verify live user opt-in and live SRS due vocabulary counts via `DueVocabularyLookupPort` (`VocabularyDueLookupAdapter`) before sending, retry transient errors with bounded backoff (`1m -> 5m -> 15m`, max 4 attempts), dead-letter permanent errors immediately, and prune expired terminal logs after 30 days.
- **Schedulers**: `LearningReminderScheduler` (daily 19:00 `Asia/Ho_Chi_Minh`), `VocabularyReviewReminderScheduler` (daily 18:00 `Asia/Ho_Chi_Minh`, keyset-batched, zero enrollment requirement), `WeeklyLearningReportScheduler` (Monday 08:00 `Asia/Ho_Chi_Minh`, default disabled via `WEEKLY_REPORT_ENABLED=false`, email-only opt-in).

## 3. Event Inventory & Policy Summary
- **OTP (Direct Synchronous SMTP)**: registration OTP, resend OTP, forgot-password OTP.
- **Security (`SECURITY`, mandatory In-app + Email)**: password changed, password reset, account status updated, role updated.
- **Content Review (`CONTENT_REVIEW`, role-gated `ADMIN` / `CONTENT_CREATOR`, `contentReviewEmailEnabled`)**: course, culture article, and AI scenario submit/review/edit-request workflows.
- **Welcome (`WELCOME`)**: first Google login & email verification (`WELCOME_ACCOUNT`); `ONBOARDING_COMPLETED` stays In-app only.
- **Learning (`LEARNING`)**: course enrolled, course completed, learning path completed, level advanced (`learningEmailEnabled`); lesson completed, quiz passed/perfect, learning path preferences/applied stay In-app only.
- **Achievements & Gamification**: badge unlocked and streak milestone use `ACHIEVEMENT` (`achievementEmailEnabled`); daily XP goal, streak started, streak freeze stay In-app only; AI roleplay completed stays In-app only.
- **Reminders & Reports**: course reminder (`learningReminderEmailEnabled`), SRS vocab reminder (`vocabularyReminderEmailEnabled`, default false), weekly report (`weeklyReportEmailEnabled`, default false), system broadcast/test (`systemEmailEnabled`, default false).

## 4. Configuration & Tables
- **Env / Compose Parity**: `application.yml`, `.env.example`, `deployment/compose.yml` expose `APP_FRONTEND_URL`/`FRONTEND_ORIGIN`, `SUPPORT_EMAIL`/`MAIL_SUPPORT_EMAIL`, `MAIL_*`, `NOTIFICATION_EMAIL_ENABLED`, `LEARNING_REMINDER_*`, `VOCABULARY_REMINDER_*`, `WEEKLY_REPORT_*`, `EMAIL_OUTBOX_*`.
- **Tables**: `users` (+ 7 email preference columns in `V66`), `email_outbox` (`V67`), `notifications`, `learning_events`, `vocabulary_entries`, `vocabulary_review_states`, `vocabulary_review_logs`, `study_time_daily`, `xp_transactions`, `user_badges`, `enrollments`, `lesson_progress`.
- **Verified Limitation**: Weekly report omits "words newly mastered this week" because `vocabulary_review_states` does not persist historical `repetition_count >= 3` transition timestamps.
- **Final Audit (`2026-12-09`)**: Recorded in `docs/technical/system-final-audit.md` (`READY WITH CONDITIONS`). 397/397 BE pure unit tests pass, `mvn package` succeeds, local MySQL 8.4 container (`127.0.0.1:3307`) ran Flyway `V1..V67` (`success=1`), `compose config --quiet` succeeds, FE Settings/Support/Auth tests (10/10) & lint/type-check/Vite build pass; DB `@SpringBootTest` integration suite requires isolated `hola_vietnamese_test` schema and 1 pre-existing failure remains at FE `qa/dictionary-contract.test.mjs:40`.
