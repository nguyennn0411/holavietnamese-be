# HolaVietnamese Email Implementation Checklist

Update status after every phase: `PENDING` | `IN_PROGRESS` | `COMPLETED` | `BLOCKED`.

## Phase 0: Baseline & Context Verification
- [COMPLETED] Check git status, active branch (`andc`), existing HTML templates, and Local/VPS configs
- [COMPLETED] Verify max Flyway migration version (`V65`) across local and remote branches
- [COMPLETED] Audit official support email (`support@holavietnamese.online`) and `Reply-To` in FE & BE
- [COMPLETED] Create `docs/technical/email-system-context.md` and `docs/technical/email-implementation-checklist.md`
- [COMPLETED] Record baseline test state (BE 368 pure unit tests pass; FE Vite build + 8/8 auth/support tests pass; DB `@SpringBootTest` blocked by absent sandbox MySQL `127.0.0.1:3307`)

## Phase 1: Email Notification Policy
- [COMPLETED] Introduce `NotificationEventCode`, `EmailCategory`, and centralized `EmailNotificationPolicy`
- [COMPLETED] Attach explicit event codes/metadata in callers without breaking existing `NotificationMessage` APIs
- [COMPLETED] Separate In-app eligibility vs Email eligibility in `NotificationService`
- [COMPLETED] Add comprehensive `EmailNotificationPolicyTests` & `NotificationService` policy tests

## Phase 2: Notification Preferences & Settings UI
- [COMPLETED] Add Flyway migration `V66__add_user_email_preferences.sql` with safe legacy backfill
- [COMPLETED] Update `User`, `UserSettingsRequest`, `UserResponse`, `UserService`, `UserProgressService` (`/api/users/settings`)
- [COMPLETED] Enforce security/auth emails cannot be disabled via API or UI; role-gate editorial option for `ADMIN` / `CONTENT_CREATOR`
- [COMPLETED] Extend FE Settings UI (`SettingsPage.jsx`, `userSettingsService.js`, `learnerService.js`) with bilingual VI/EN, loading/saving/error rollback
- [COMPLETED] Add BE and FE tests for preferences

## Phase 3: SRS Vocabulary Review Reminder
- [COMPLETED] Add `VocabularyReviewReminderScheduler` with keyset batching & aggregated due-word query matching `VocabularyMasterySummaryService`
- [COMPLETED] Enforce learner role, verified email, active status, daily timezone idempotency (`VOCABULARY_REVIEW_REMINDER:{userId}:{localDate}`), zero course-enrollment requirement
- [COMPLETED] Add `vocabulary-reminder.html` template + plain text + pluralization + verified CTA route `/vocabulary/review`
- [COMPLETED] Add scheduler unit tests covering all SRS due/mastered/empty/opt-out/pagination cases

## Phase 4: Async Email Outbox, Retry & Delivery Log
- [COMPLETED] Add Flyway migration `V67__create_email_outbox.sql` with unique `idempotency_key` and lock/cleanup indexes
- [COMPLETED] Implement `EmailOutbox`, `EmailOutboxRepository`, `EmailOutboxService`, `EmailOutboxPort`, `EmailOutboxWorker`
- [COMPLETED] Move notification email dispatch exclusively to transactional outbox (no duplicate direct send; OTP stays synchronous)
- [COMPLETED] Implement bounded retry (`1m`, `5m`, `15m`, max 4 attempts), permanent-failure classification, stale-lock recovery, live pre-send eligibility/due-count re-check, and retention cleanup
- [COMPLETED] Add thorough outbox, concurrency/claim, retry, and recovery tests

## Phase 5: Weekly Learning Report
- [COMPLETED] Add `WeeklyLearningReportScheduler` (Monday 08:00 `Asia/Ho_Chi_Minh`, default `false`)
- [COMPLETED] Query verified weekly stats (`study_time_daily`, `lesson_progress`, `learning_events`, `vocabulary_entries`, `vocabulary_review_logs`, `xp_transactions`, `user_badges`, `users.streak_count`), skip zero-activity weeks
- [COMPLETED] Add `weekly-report.html` template + plain text + verified CTA route `/progress`
- [COMPLETED] Add unit tests covering month/year boundaries, empty weeks, opt-out, idempotency

## Phase 6: Final Integration, Env/Docker & Handoff
- [COMPLETED] Update `application.yml`, `.env.example`, `deployment/compose.yml` with new env vars
- [COMPLETED] Refresh browser HTML previews including `vocabulary-reminder.html` and `weekly-report.html`
- [COMPLETED] Run full BE pure unit tests + Maven package + Migration/Architecture tests + FE build & tests
- [COMPLETED] Finalize context, checklist, and Phase XXI handoff report
