# HolaVietnamese System Final Audit & Regression Report

## 1. Tổng quan
- **Ngày kiểm tra**: 2026-12-09
- **Git branch**: `andc` (`holavietnamese-be` HEAD `521b5c9 Update ai roleplay`; `holavietnamese_fe` HEAD `50f4396 Merge pull request #38 from nguyennn0411/backup`, kèm các thay đổi Email & Notification hiện tại chưa commit).
- **Phạm vi kiểm tra**: Khởi động Backend local (IntelliJ IDEA / HikariCP / Flyway / Tomcat), hệ thống HTML Email Template, Email Policy, Notification Preferences (`V66` + Settings UI), SRS Vocabulary Review Reminder, Transactional Email Outbox (`V67` + Retry + Worker), Weekly Learning Report, Learning Reminder, Auth/OTP, bảo toàn SRS, Compose/Env parity Local & VPS, và regression test Backend/Frontend.
- **Môi trường kiểm tra**: Windows 11, Java 21, Spring Boot 3.5.5, Maven 3.9+, Docker MySQL 8.4.13 (`127.0.0.1:3307`), Node.js test runner, Vite 8.3.1, ESLint 10.13.0.

## 2. Kết quả theo module

| Module | Trạng thái | Lỗi phát hiện | Đã sửa | Ghi chú |
| --- | --- | --- | --- | --- |
| Authentication | PASS | Không | N/A | OTP đăng ký 10p, quên mật khẩu 15p; resend ghi đè OTP cũ; không ghi OTP vào log; ẩn OTP trên production; lỗi SMTP trả `MAIL_DELIVERY_FAILED`. OAuth Google trên DB integration test chưa chạy (`NOT TESTED`). |
| Email Service | PASS | Không | N/A | `JavaMailSender` + multipart HTML/plain-text UTF-8, escape động, chống CRLF injection, `support@holavietnamese.online` + `Reply-To`, phân loại lỗi permanent vs transient. Hiển thị trên Gmail/Outlook thực tế cần test thủ công. |
| Notification Service | PASS | Không | N/A | Khử trùng lặp qua cả `notifications.event_key` và `email_outbox.idempotency_key`; chỉ enqueue qua outbox khi bật outbox; phân quyền `/api/notifications/*` & broadcast `ADMIN` chuẩn. |
| Email Policy | PASS | Không | N/A | Phân loại thuần qua `NotificationEventCode`; hoàn thành bài học/quiz/onboarding/XP/roleplay chỉ giữ In-App. |
| Notification Preferences | PASS | BUG-03 (UI debounce) | Có | `V66` đã migrate trên MySQL 8.4 local; Security khóa cứng; Editorial giới hạn `ADMIN`/`CONTENT_CREATOR`; sửa `setTimeout` ngoài `setForm` updater trong `SettingsPage.jsx`. |
| Email Outbox | PASS | Không | N/A | `V67` đã migrate trên MySQL 8.4 local; atomic lease claim (`lock_owner`, `locked_until`), không giữ DB TX khi gọi SMTP, pre-send check user opt-in và live SRS due count, xóa log quá hạn 30 ngày. |
| Email Retry | PASS | Không | N/A | Exponential backoff `1m -> 5m -> 15m` tối đa 4 lần; lỗi vĩnh viễn (`INVALID_EMAIL`, `550`/`5.1.1`) chuyển `FAILED_PERMANENT` ngay; khôi phục stale lock. Semantics là at-least-once (`SENT` = SMTP đã chấp nhận). |
| Learning Reminder | PASS | Không | N/A | Cron `0 0 19 * * *` (`Asia/Ho_Chi_Minh`), nhắc enrollment > 24h, tôn trọng `notifications_enabled` hoặc `learning_reminder_email_enabled`. Trigger cron thực tế lúc 19h `NOT TESTED`. |
| Vocabulary Reminder | PASS | Không | N/A | Cron `0 0 18 * * *` (`Asia/Ho_Chi_Minh`), keyset pagination, query due khớp `VocabularyMasterySummaryService` (gồm cả `MASTERED` đến hạn), không yêu cầu enroll khóa học, CTA `/vocabulary/review`. |
| Weekly Report | PASS | BUG-02 (race batch) | Có | Mặc định `WEEKLY_REPORT_ENABLED=false`, Thứ Hai 08:00 (`Asia/Ho_Chi_Minh`), email-only opt-in, xử lý giao tháng/năm, bỏ qua tuần 0 hoạt động, bỏ qua chỉ số chưa có timestamp nguồn; thêm catch `DataIntegrityViolationException`. |
| Vocabulary SRS | PASS | Không | N/A | Thuật toán SRS (`NEW`/`LEARNING`/`REVIEW`/`MASTERED`, EF, interval) giữ nguyên; unit tests & FE SRS QA pass. `@SpringBootTest` DB flow tests `NOT TESTED`. |
| Learning / AI / Explore / Culture / Admin / Content Creator | PASS | Không | N/A | Toàn bộ unit test module & FE QA liên quan pass; `@SpringBootTest` integration suite chưa chạy do thiếu DB `hola_vietnamese_test`. |
| Frontend | PARTIAL | BUG-03 + 1 pre-existing fail | Có (BUG-03) | 10/10 Settings/Support/Auth tests pass; ESLint, `npm run lint`, `npm run type-check`, `npm run build` pass. `qa/*.test.mjs` pass 179/180 (1 fail có sẵn từ trước tại `qa/dictionary-contract.test.mjs:40`). |
| Database & Flyway | PASS | BUG-01 (local MySQL stopped) | N/A | `MigrationTiDbCompatibilityTests` pass; trên MySQL 8.4 Docker `hola_vietnamese`, Flyway đã chạy sạch `V1..V67` (`installed_rank = 67`, `success = 1`), JPA `validate` pass. Test tạo mới DB `hola_vietnamese_test` bị từ chối quyền tạo DB. |
| Docker | PASS | Không | N/A | `docker compose --env-file holavietnamese-be\.env.example -f holavietnamese-be\deployment\compose.yml config --quiet` exit `0`; biến môi trường đồng bộ `application.yml`. |

## 3. Danh sách lỗi và giới hạn kỹ thuật

| ID | Severity | Module | Nguyên nhân | Cách sửa | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BUG-01 | P0 (Local Ops) | Database / Startup | Khi chạy `BackendApplication` trong IntelliJ IDEA trước `01:36:31 +07:00`, MySQL container `hola-vietnamese-mysql-mysql-1` trên `127.0.0.1:3307` chưa khởi tạo xong/chưa chạy, dẫn tới TCP `Connection refused: getsockopt` (`08S01`) và `FlywaySqlException`. Thông báo `"No active profile set"` là hành vi mặc định bình thường (repo đọc `.env` trực tiếp từ `application.yml`). | Đợi MySQL Docker ở trạng thái `healthy` trước khi chạy `BackendApplication` (hoặc chạy `.\scripts\dev\start-mysql.ps1`). Đã xác minh IntelliJ process `PID 4324` boot thành công ở `01:36:33`, Flyway `V1..V67` (`success = 1`), Tomcat port `8080` phản hồi HTTP `200`. Không sửa cấu hình không lỗi. | RESOLVED (Verified live at 01:36:33) |
| BUG-02 | P1 | Weekly Report Scheduler | Trong `WeeklyLearningReportScheduler.enqueueReport()`, nếu hai instance chạy song song và đụng unique constraint `uk_email_outbox_idempotency` trên một user, exception chưa được bắt cục bộ có thể làm gián đoạn phần còn lại của batch. | Bắt `DataIntegrityViolationException` theo từng user trong `WeeklyLearningReportScheduler.java` để log debug và tiếp tục batch. | FIXED & TESTED (`continuesBatchWhenSingleUserHitsDuplicateConstraintRace`) |
| BUG-03 | P2 | Frontend Settings UI | `SettingsPage.jsx` gọi `clearTimeout`/`setTimeout` bên trong `setForm(prev => ...)` (không an toàn với React 19 StrictMode) và chưa reset `lastFailedFormRef` khi load lại. | Tách debounce sang `draftFormRef` bên ngoài `setForm` và reset `lastFailedFormRef.current = null` trong `load()`. | FIXED & TESTED (`ESLint`, `type-check`, `vite build`, `user-settings.test.mjs`) |
| PRE-01 | P2 (Pre-existing) | Frontend Dictionary QA | Test `qa/dictionary-contract.test.mjs:40` thất bại có sẵn trên nhánh `andc` (liên quan thay đổi màn quản lý từ điển trước đợt Email/Notification). | Ngoài phạm vi Email & Notification; giữ nguyên để tránh tác động module khác. | OPEN (Unchanged) |

**Giới hạn nghiệp vụ đã xác nhận**:
- **At-least-once outbox delivery**: nếu SMTP server chấp nhận email (`mailSender.send` thành công) nhưng backend sập trước khi lưu `status = SENT`, worker khác khi recover stale lock có thể gửi lại. Trạng thái `SENT` chỉ xác nhận SMTP đã tiếp nhận thư.
- **Weekly Report metrics**: chỉ số "số từ mới thành thạo trong tuần" được chủ động bỏ qua vì bảng `vocabulary_review_states` không lưu timestamp lịch sử thời điểm đạt `repetition_count >= 3`.

## 4. Kết quả test
- **Backend pure unit tests (`mvn test` loại trừ integration cần DB `hola_vietnamese_test`)**: **397/397 pass, 0 fail, 0 skip** (`BUILD SUCCESS`), chạy sau sửa đổi code cuối cùng (`ArchitectureStructureTests` 4/4, `MigrationTiDbCompatibilityTests` 1/1, `EmailNotificationPolicyTests` 2/2, `EmailOutboxServiceTests` 9/9, `EmailSystemTests` 14/14, `NotificationPreferencesTests` 3/3, `NotificationServiceTests` 8/8, `VocabularyReviewReminderSchedulerTests` 4/4, `WeeklyLearningReportSchedulerTests` 5/5, `UserProgressServiceTests` 5/5, cùng toàn bộ unit tests SRS/Learning/AI/Explore/Culture/Admin).
- **Backend package build**: `mvn -B -f holavietnamese-be\pom.xml package -DskipTests` -> **`BUILD SUCCESS`** (`target/backend-0.0.1-SNAPSHOT.jar`).
- **Live Local Runtime & Flyway DB Check (MySQL 8.4 `127.0.0.1:3307`)**: `BackendApplication` (IntelliJ IDEA `PID 4324`, khởi động trước khi bổ sung bản vá `BUG-02`) xác nhận `flyway_schema_history` áp dụng thành công `V1..V67`, `GET /api/courses` `200`, `GET /api/site-content` `200`, `GET /api/culture/articles` `200`, các API cần auth trả `401`.
- **Frontend tests (`node --import ./qa/register-alias-loader.mjs --test`)**:
  - Targeted Email/Settings/Auth QA (`user-settings.test.mjs`, `support-email.test.mjs`, `auth-email-verification.test.mjs`): **10/10 pass**.
  - Toàn bộ `qa/*.test.mjs`: **179/180 pass, 1 fail** (pre-existing `qa/dictionary-contract.test.mjs:40`).
- **Frontend quality & build**: ESLint cho file sửa + `npm run lint` + `npm run type-check` -> **exit 0**; `npm run build` -> **built in 7.80s**.
- **Docker Compose validation**: `docker compose --env-file holavietnamese-be\.env.example -f holavietnamese-be\deployment\compose.yml config --quiet` -> **exit 0**.
- **Test chưa thể chạy**: Nhóm `@SpringBootTest` integration tests (`BackendApplicationTests`, `*IntegrationTests`, `VocabularyNotebookFlowTests`, v.v.) và bài test nâng cấp riêng biệt `V65 -> V66 -> V67` chưa chạy do chưa cấp/tạo schema `hola_vietnamese_test` trong môi trường kiểm thử.

## 5. Thay đổi source code tổng hợp
- **Common Contracts**: `NotificationEventCode.java`, `EmailCategory.java`, `EmailNotificationPolicy.java`, `EmailOutboxPort.java`, `DueVocabularyLookupPort.java`, `NotificationMessage.java`, `NotificationProperties.java`.
- **Migrations**: `V66__add_user_email_preferences.sql`, `V67__create_email_outbox.sql`.
- **Backend Services & Entities**: `EmailService.java`, `EmailTemplateRenderer.java`, `EmailLinkResolver.java`, `EmailProperties.java`, `EmailOutbox.java`, `EmailOutboxStatus.java`, `EmailOutboxRepository.java`, `EmailOutboxService.java`, `EmailOutboxWorker.java`, `NotificationService.java`, `User.java`, `UserSettingsRequest.java`, `UserResponse.java`, `UserService.java`, `UserProgressService.java`, `VocabularyReviewReminderScheduler.java`, `VocabularyDueLookupAdapter.java`, `WeeklyLearningReportScheduler.java`, và gắn event code tại các notification callers.
- **Templates**: 14 template/component HTML trong `src/main/resources/templates/email/` (gồm mới nhất `vocabulary-reminder.html` và `weekly-report.html`).
- **Config**: `application.yml`, `holavietnamese-be/.env.example`, `holavietnamese-be/deployment/compose.yml`, `holavietnamese_fe/.env.example`, `holavietnamese_fe/.github/workflows/deploy-vps.yml`.
- **Frontend**: `src/config/support.js`, `SettingsPage.jsx`, `EmailNotificationPreferencesCard.jsx`, `userSettingsService.js`, `learnerService.js`, `AppFooter.jsx`, `AuthFooter.jsx`, `AdminSettingsPage.jsx`.
- **Tests**: `EmailNotificationPolicyTests.java`, `NotificationPreferencesTests.java`, `EmailOutboxServiceTests.java`, `VocabularyReviewReminderSchedulerTests.java`, `WeeklyLearningReportSchedulerTests.java`, cập nhật `NotificationServiceTests.java`, `EmailSystemTests.java`, `UserProgressServiceTests.java`, `AuthenticationServiceOtpTests.java`, `CourseReviewServiceTests.java`, `qa/user-settings.test.mjs`, `qa/support-email.test.mjs`.

## 6. Configuration cần đồng bộ (Local & VPS)
- Bổ sung hoặc giữ nguyên mặc định trên `.env` / môi trường deploy VPS:
  - `APP_FRONTEND_URL` (`http://localhost:5173` local, `https://holavietnamese.online` VPS)
  - `SUPPORT_EMAIL=support@holavietnamese.online`, `MAIL_SUPPORT_EMAIL=support@holavietnamese.online`, `VITE_SUPPORT_EMAIL=support@holavietnamese.online`
  - `APP_AUTH_DEV_OTP_RESPONSE_ENABLED` (`true` local, **`false` trên VPS production**)
  - `NOTIFICATION_EMAIL_ENABLED=true`
  - `LEARNING_REMINDER_ENABLED=true`, `LEARNING_REMINDER_CRON=0 0 19 * * *`, `LEARNING_REMINDER_ZONE=Asia/Ho_Chi_Minh`
  - `VOCABULARY_REMINDER_ENABLED=true`, `VOCABULARY_REMINDER_CRON=0 0 18 * * *`, `VOCABULARY_REMINDER_ZONE=Asia/Ho_Chi_Minh`, `VOCABULARY_REMINDER_MIN_DUE_WORDS=1`
  - `WEEKLY_REPORT_ENABLED=false` (bật `true` khi sẵn sàng mở tính năng), `WEEKLY_REPORT_CRON=0 0 8 * * MON`, `WEEKLY_REPORT_ZONE=Asia/Ho_Chi_Minh`
  - `EMAIL_OUTBOX_ENABLED=true`, `EMAIL_OUTBOX_POLL_DELAY_MS=10000`, `EMAIL_OUTBOX_BATCH_SIZE=20`, `EMAIL_OUTBOX_MAX_ATTEMPTS=4`, `EMAIL_OUTBOX_LOCK_SECONDS=120`, `EMAIL_OUTBOX_RETENTION_DAYS=30`, `EMAIL_OUTBOX_CLEANUP_CRON=0 30 3 * * *`

## 7. Manual Testing Checklist (trước khi deploy Production)
1. **IntelliJ Startup Safeguard**: Khi phát triển local, luôn chạy `.\scripts\dev\start-mysql.ps1` và đợi container `hola-vietnamese-mysql-mysql-1` báo `healthy` trên port `3307` trước khi bấm Run `Holavietnamese` trong IntelliJ IDEA (Working Directory = `holavietnamese-be`). Khởi động lại process IntelliJ hiện tại (`PID 4324`) để nạp bản vá duplicate-race mới nhất của `WeeklyLearningReportScheduler`.
2. **Real-DB Integration Suite**: Tạo database kiểm thử biệt lập `hola_vietnamese_test`, chạy toàn bộ `@SpringBootTest` integration tests (`BackendApplicationTests`, `VocabularyNotebookFlowTests`, `CourseReviewWorkflowIntegrationTests`, `LearningPathIntegrationTests`, v.v.) và test nâng cấp thử từ snapshot `V65 -> V66 -> V67` trên môi trường staging/TiDB thử nghiệm.
3. **Real Email Client Smoke Test**: Gửi 1 bộ email mẫu tới hộp thư thật trên Gmail và Outlook (OTP, Welcome, Security, Vocabulary Reminder, Weekly Report) kiểm tra giao diện Desktop/Mobile/Dark Mode, hiển thị ảnh logo HTTPS và các nút CTA dẫn đúng route `/vocabulary/review`, `/progress`, `/settings`.
4. **UI Live Session Check**: Đăng nhập lần lượt bằng `LEARNER`, `CONTENT_CREATOR`, `ADMIN` trên trình duyệt thực tế, bật/tắt từng preference trên `/settings`, reload trang, kiểm tra chuông SSE khi đổi/đăng xuất tài khoản.
5. **Pre-existing FE Test**: Xử lý hoặc xác nhận lỗi có sẵn tại `holavietnamese_fe/qa/dictionary-contract.test.mjs:40`.

## 8. Kết luận
**Trạng thái sẵn sàng triển khai: READY WITH CONDITIONS**

Lý do:
- Toàn bộ hệ thống email, policy phân kênh In-App/Email, preferences (`V66`), outbox/retry (`V67`), nhắc ôn SRS, báo cáo tuần và giao diện Settings đã được triển khai đúng nghiệp vụ, bảo toàn thuật toán SRS, đóng gói JAR thành công (`mvn package`), pass 397/397 BE unit tests, pass 10/10 FE email/settings QA tests, `lint`/`type-check`/`vite build` và Docker Compose validation, đồng thời chạy Flyway `V1..V67` thành công trên MySQL 8.4 local.
- Chưa chọn `READY` hoàn toàn vì vẫn còn các điều kiện cần xác nhận thực tế trước khi deploy production: chạy `@SpringBootTest` integration tests với `hola_vietnamese_test`, kiểm thử nâng cấp schema `V65 -> V67` trên bản sao DB staging/TiDB, kiểm tra hiển thị thực tế trên Gmail/Outlook, khởi động lại process IntelliJ để nạp bản vá cuối ở `WeeklyLearningReportScheduler`, và rà soát 1 lỗi QA có sẵn ở `dictionary-contract.test.mjs`.
