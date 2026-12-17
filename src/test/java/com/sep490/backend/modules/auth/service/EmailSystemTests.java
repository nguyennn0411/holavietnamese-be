package com.sep490.backend.modules.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.auth.service.EmailTemplateRenderer.RenderedEmail;
import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mock.env.MockEnvironment;

/**
 * Kiểm thử tạo và gửi email giao dịch của HolaVietnamese.
 * Loại kiểm thử: Unit Test với mail sender giả lập hoặc chặn gửi mạng.
 * Bao gồm OTP, mẫu thông báo, URL an toàn, MIME UTF-8 và thống kê học tập.
 */
class EmailSystemTests {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC);

    // Trường hợp: Gửi OTP xác minh 482913 có hạn 10 phút.
    // Mong đợi: MIME HTML/plain text có mã và thời hạn, tiêu đề/preheader không lộ OTP,
    // logo và địa chỉ hỗ trợ đúng, HTML không chứa script.
    @Test
    void registrationVerificationEmailRendersExactSubjectOtpExpiryAndNoSecretInSubjectOrPreheader() throws Exception {
        JavaMailSender sender = mockMailSender();
        EmailService service = configuredEmailService(sender, "https://holavietnamese.online");

        boolean sent = service.sendRegistrationVerificationOtp("learner@example.com", "482913", 10L);

        assertThat(sent).isTrue();
        MimeMessage sentMime = captureSingleSentMime(sender);
        assertThat(sentMime.getSubject()).isEqualTo("Verify your HolaVietnamese account");
        assertThat(sentMime.getFrom()[0].toString()).contains("HolaVietnamese").contains("no-reply@holavietnamese.com");

        ExtractedContent parts = extractParts(sentMime);
        assertThat(parts.hasAlternativeMultipart()).isTrue();
        assertThat(sentMime.getHeader("Reply-To")).isNull();
        assertThat(parts.plainText())
                .contains("482913")
                .contains("10 minutes")
                .contains("support@holavietnamese.online");
        assertThat(parts.html())
                .contains("Verify your email")
                .contains("482913")
                .contains("Valid for 10 minutes")
                .contains("Keep this code private")
                .contains("mailto:support@holavietnamese.online")
                .contains("alt=\"HolaVietnamese\"")
                .contains("https://holavietnamese.online/design/hola-vietnamese-logo.png")
                .doesNotContain("<script");
        // Verify OTP never appears in preheader or subject
        String rawMime = toRawMimeString(sentMime);
        assertThat(sentMime.getSubject()).doesNotContain("482913");
        assertThat(extractPreheaderText(parts.html())).doesNotContain("482913");
        assertThat(rawMime).contains("multipart/alternative");
    }

    // Trường hợp: Hiển thị OTP với thời hạn 1 phút và 7 phút.
    // Mong đợi: Mẫu email đổi đúng số phút và số ít/nhiều.
    @Test
    void verificationRespectsPassedExpiryMinutesDynamically() {
        EmailLinkResolver resolver = new EmailLinkResolver("https://holavietnamese.online");
        EmailTemplateRenderer renderer = new EmailTemplateRenderer(resolver, FIXED_CLOCK);

        RenderedEmail oneMinute = renderer.renderRegistrationVerificationOtp("123456", 1L);
        RenderedEmail sevenMinutes = renderer.renderRegistrationVerificationOtp("123456", 7L);

        assertThat(oneMinute.htmlBody()).contains("Valid for 1 minute");
        assertThat(sevenMinutes.htmlBody()).contains("Valid for 7 minutes");
    }

    // Trường hợp: Gửi mã đặt lại mật khẩu khi mail bị tắt rồi khi bật.
    // Mong đợi: Khi tắt không gửi/không ghi OTP vào log; khi bật có OTP trong thân email,
    // hạn 15 phút, không lộ trong preheader và không đặt Reply-To.
    @Test
    void passwordResetEmailUses15MinExpiryAndDoesNotLogOtpWhenMailDisabled() throws Exception {
        JavaMailSender sender = mock(JavaMailSender.class);
        EmailProperties props = new EmailProperties();
        EmailLinkResolver resolver = new EmailLinkResolver("https://holavietnamese.online", props);
        EmailTemplateRenderer renderer = new EmailTemplateRenderer(resolver, FIXED_CLOCK);
        EmailService disabledService = new EmailService(
                sender, renderer, props, false, "", "");

        Logger logger = (Logger) LoggerFactory.getLogger(EmailService.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            boolean sent = disabledService.sendPasswordResetOtp("user@example.com", "918273");
            assertThat(sent).isFalse();
            assertThat(appender.list)
                    .isNotEmpty()
                    .noneSatisfy(event -> assertThat(event.getFormattedMessage()).contains("918273"));
        } finally {
            logger.detachAppender(appender);
        }

        JavaMailSender activeSender = mockMailSender();
        EmailService activeService = configuredEmailService(activeSender, "https://holavietnamese.online");
        assertThat(activeService.sendPasswordResetOtp("user@example.com", "918273")).isTrue();
        MimeMessage sentMime = captureSingleSentMime(activeSender);
        assertThat(sentMime.getSubject()).isEqualTo("Reset your HolaVietnamese password");
        assertThat(sentMime.getHeader("Reply-To")).isNull();
        ExtractedContent parts = extractParts(sentMime);
        assertThat(extractPreheaderText(parts.html())).doesNotContain("918273");
        assertThat(parts.html())
                .contains("Reset your password")
                .contains("918273")
                .contains("Valid for 15 minutes")
                .contains("support@holavietnamese.online")
                .contains("mailto:support@holavietnamese.online");
    }

    // Trường hợp: Render email chào mừng, huy hiệu và nhắc học với tên/đường dẫn khác nhau.
    // Mong đợi: CTA trỏ đúng trang thực, tên trống có lời chào dự phòng,
    // emoji không xuất hiện trong tiêu đề huy hiệu.
    @Test
    void welcomeLearningAchievementStreakAndReminderEmailsBuildContextualCtasAndRealUrls() throws Exception {
        EmailLinkResolver prodResolver = new EmailLinkResolver("https://holavietnamese.online");
        EmailTemplateRenderer renderer = new EmailTemplateRenderer(prodResolver, FIXED_CLOCK);

        // Welcome
        RenderedEmail welcome = renderer.renderNotification("Nguyễn Minh Quân",
                NotificationMessage.standard(
                        "Xác minh email thành công",
                        "Chào mừng bạn.",
                        NotificationType.WELCOME,
                        "/onboarding").withEnglish(
                        "Email verified",
                        "Welcome to HolaVietnamese. Set your learning goals to get started."));
        assertThat(welcome.htmlBody())
                .contains("Hello Nguyễn Minh Quân,")
                .contains("Learn Vietnamese through culture and real-life conversation")
                .contains("href=\"https://holavietnamese.online/onboarding\"")
                .contains("Complete Onboarding");
        assertThat(welcome.plainText()).contains("https://holavietnamese.online/onboarding");

        // Achievement with emoji cleanup and missing recipient name
        RenderedEmail achievement = renderer.renderNotification("   ",
                NotificationMessage.standard(
                        "Huy hiệu",
                        "Nội dung",
                        NotificationType.ACHIEVEMENT,
                        "/achievements?badgeId=5").withEnglish(
                        "Badge unlocked: First Steps 🏆",
                        "Congratulations! You earned the \"First Steps\" badge (+50 XP)."));
        assertThat(achievement.subject()).isEqualTo("HolaVietnamese: Badge unlocked: First Steps");
        assertThat(achievement.htmlBody())
                .contains("Hello,")
                .contains("+50 XP")
                .contains("https://holavietnamese.online/achievements?badgeId=5")
                .contains("View Achievements")
                .doesNotContain("🏆");

        // Streak & Daily reminder
        RenderedEmail reminder = renderer.renderNotification("Alex",
                NotificationMessage.standard(
                        "Nhắc học",
                        "Học ngay",
                        NotificationType.LESSON,
                        "/learn/12").withEnglish(
                        "Ready for today's Vietnamese lesson?",
                        "Continue \"Vietnamese A1\" and keep your learning streak going."));
        assertThat(reminder.htmlBody())
                .contains("https://holavietnamese.online/learn/12")
                .contains("Continue Course");
    }

    // Trường hợp: Render cảnh báo bảo mật và phản hồi duyệt nội dung cho admin/người tạo.
    // Mong đợi: Tiêu đề, email hỗ trợ và CTA đúng trang tài khoản hoặc khu vực quản trị/biên tập.
    @Test
    void securityAndContentReviewTemplatesRespectRoleLinksAndNeutralSecurityCopy() {
        EmailLinkResolver resolver = new EmailLinkResolver("https://holavietnamese.online");
        EmailTemplateRenderer renderer = new EmailTemplateRenderer(resolver, FIXED_CLOCK);

        RenderedEmail security = renderer.renderNotification("Trần Thảo Vy",
                NotificationMessage.mandatory(
                        "Đổi mật khẩu",
                        "Đã đổi mật khẩu.",
                        NotificationType.SECURITY,
                        "/settings").withEnglish(
                        "Password changed",
                        "Your account password was changed. Contact support immediately if this was not you."));
        assertThat(security.subject()).isEqualTo("HolaVietnamese Security Alert: Password changed");
        assertThat(security.replyTo()).isEqualTo("support@holavietnamese.online");
        assertThat(security.htmlBody())
                .contains("Account Security Notice")
                .contains("https://holavietnamese.online/settings")
                .contains("Review Account Settings")
                .contains("support@holavietnamese.online")
                .contains("mailto:support@holavietnamese.online");

        RenderedEmail adminReview = renderer.renderNotification("Admin",
                NotificationMessage.mandatory(
                        "Chờ duyệt",
                        "Nội dung",
                        NotificationType.CONTENT_REVIEW,
                        "/admin/courses/42").withEnglish(
                        "New course awaiting review",
                        "The course \"Survival Vietnamese\" was submitted for approval."));
        assertThat(adminReview.htmlBody())
                .contains("Pending Review")
                .contains("https://holavietnamese.online/admin/courses/42")
                .contains("Open Admin Review");

        RenderedEmail creatorRejected = renderer.renderNotification("Creator",
                NotificationMessage.mandatory(
                        "Cần sửa",
                        "Phản hồi",
                        NotificationType.CONTENT_REVIEW,
                        "/content/culture/art-1").withEnglish(
                        "Culture article needs changes",
                        "The article \"Tet Traditions\" needs changes. Feedback: Add tone marks to dialogue."));
        assertThat(creatorRejected.htmlBody())
                .contains("Needs Changes")
                .contains("https://holavietnamese.online/content/culture/art-1")
                .contains("Open Content Workspace");
    }

    // Trường hợp: Tên/ngữ cảnh email chứa HTML, cú pháp mẫu, CRLF và URL javascript.
    // Mong đợi: Escape nội dung, loại xuống dòng khỏi subject và bỏ CTA của URL nguy hiểm.
    @Test
    void escapesHtmlTagsTemplateSyntaxLongTextAndInjectedSubjectsAndUrls() throws Exception {
        JavaMailSender sender = mockMailSender();
        EmailService service = configuredEmailService(sender, "https://holavietnamese.online");
        String longFeedback = "Line 1: Review details.\n" + "Detail segment. ".repeat(40);
        NotificationMessage unsafeMessage = NotificationMessage.mandatory(
                "Tieu de\r\nBcc: attacker@evil.test",
                "Noi dung",
                NotificationType.SYSTEM,
                "javascript:alert(1)").withEnglish(
                "Alert <script>alert('xss')</script>\r\nBcc: evil@attacker.com",
                "{{OTP_CODE}} <img src=x onerror=alert(1)> & " + longFeedback);

        boolean sent = service.sendNotification("learner@example.com", "<b>Quân</b>", unsafeMessage);

        assertThat(sent).isTrue();
        MimeMessage sentMime = captureSingleSentMime(sender);
        assertThat(sentMime.getSubject()).doesNotContain("\r").doesNotContain("\n");
        ExtractedContent parts = extractParts(sentMime);
        assertThat(parts.html())
                .contains("Hello &lt;b&gt;Quân&lt;/b&gt;,")
                .contains("&lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt;")
                .contains("{{OTP_CODE}} &lt;img src=x onerror=alert(1)&gt; &amp; Line 1: Review details.<br />")
                .doesNotContain("<script>")
                .doesNotContain("<img src=x")
                .doesNotContain("javascript:alert(1)")
                // Invalid javascript: linkUrl omits CTA button completely
                .doesNotContain("View Details");
    }

    // Trường hợp: Giải URL nội bộ, URL ngoài, URL có userinfo và origin localhost/prod.
    // Mong đợi: Chỉ chấp nhận đường dẫn cùng origin hợp lệ; môi trường local được nhận diện,
    // logo vẫn dùng URL HTTPS công khai.
    @Test
    void linkResolverRejectsUntrustedExternalHostsAndAcceptsLocalDevAndProdOrigin() {
        EmailLinkResolver prod = new EmailLinkResolver("https://holavietnamese.online/");
        assertThat(prod.resolveNotificationUrl("/learn/5")).contains("https://holavietnamese.online/learn/5");
        assertThat(prod.resolveNotificationUrl("https://holavietnamese.online/achievements?badgeId=2"))
                .contains("https://holavietnamese.online/achievements?badgeId=2");
        assertThat(prod.resolveNotificationUrl("https://evil.com/phishing")).isEmpty();
        assertThat(prod.resolveNotificationUrl("//evil.com/phishing")).isEmpty();
        assertThat(prod.resolveNotificationUrl("http://localhost:5173/courses")).isEmpty();
        assertThat(prod.resolveNotificationUrl("https://user:pass@holavietnamese.online/settings")).isEmpty();
        assertThat(prod.resolveNotificationUrl(null)).isEmpty();
        assertThat(prod.isLocalDevelopmentOrigin()).isFalse();

        EmailLinkResolver local = new EmailLinkResolver("http://localhost:5173");
        assertThat(local.resolveNotificationUrl("/courses/1/learn")).contains("http://localhost:5173/courses/1/learn");
        assertThat(local.resolveLogoUrl()).isEqualTo("https://holavietnamese.online/design/hola-vietnamese-logo.png");
        assertThat(local.isLocalDevelopmentOrigin()).isTrue();
    }

    // Trường hợp: SMTP lỗi khi gửi tin hệ thống không có link; render tin hệ thống và Roleplay.
    // Mong đợi: Gửi thất bại trả false, tin không link không có CTA;
    // Roleplay có CTA và URL kết quả phiên.
    @Test
    void systemNotificationWithoutLinkUrlAndAiRoleplayRenderWithoutBrokenCtaAndSmtpFailureDoesNotThrow() {
        JavaMailSender failingSender = mockMailSender();
        doThrow(new MailSendException("SMTP down")).when(failingSender).send(any(MimeMessage.class));
        EmailService service = configuredEmailService(failingSender, "https://holavietnamese.online");

        boolean result = service.sendNotification("learner@example.com", "Minh",
                NotificationMessage.standard("Thông báo", "Nội dung", NotificationType.SYSTEM, null)
                        .withEnglish("System maintenance", "Scheduled maintenance tonight."));
        assertThat(result).isFalse();

        EmailTemplateRenderer renderer = new EmailTemplateRenderer(
                new EmailLinkResolver("https://holavietnamese.online"), FIXED_CLOCK);
        RenderedEmail noLink = renderer.renderNotification("Minh",
                NotificationMessage.standard("Thông báo", "Nội dung", NotificationType.SYSTEM, null)
                        .withEnglish("System maintenance", "Scheduled maintenance tonight."));
        assertThat(noLink.htmlBody()).doesNotContain("View Details");
        assertThat(noLink.plainText()).doesNotContain("View Details:");

        RenderedEmail roleplay = renderer.renderNotification("Minh",
                NotificationMessage.standard("Roleplay", "Điểm", NotificationType.SYSTEM, "/ai/roleplay/sessions/abc")
                        .withEnglish("Conversation practice completed", "You scored 92/100."));
        assertThat(roleplay.htmlBody())
                .contains("AI Roleplay")
                .contains("View Session Result")
                .contains("https://holavietnamese.online/ai/roleplay/sessions/abc");
    }

    // Trường hợp: Cấu hình origin production/local, kể cả localhost bị cấu hình nhầm ở prod.
    // Mong đợi: Link production không rò localhost, trường hợp local giữ localhost;
    // logo luôn trỏ URL HTTPS công khai.
    @Test
    void productionAndLocalEnvironmentResolutionPreventLocalhostLeaksInProduction() {
        EmailProperties props = new EmailProperties();

        // Production with APP_FRONTEND_URL overriding local frontend-origin fallback
        EmailLinkResolver appUrlOverride = new EmailLinkResolver(
                "http://localhost:5173",
                "https://holavietnamese.online/",
                false,
                props,
                new MockEnvironment());
        assertThat(appUrlOverride.homeUrl()).contains("https://holavietnamese.online");
        assertThat(appUrlOverride.resolveNotificationUrl("/learn/5"))
                .contains("https://holavietnamese.online/learn/5");
        assertThat(appUrlOverride.resolveNotificationUrl("http://localhost:5173/learn/5")).isEmpty();
        assertThat(appUrlOverride.resolveLogoUrl())
                .isEqualTo("https://holavietnamese.online/design/hola-vietnamese-logo.png");
        assertThat(appUrlOverride.isLocalDevelopmentOrigin()).isFalse();

        // Misconfigured localhost in prod profile fails safe to https://holavietnamese.online
        MockEnvironment prodEnv = new MockEnvironment();
        prodEnv.setActiveProfiles("prod");
        EmailLinkResolver prodFallback = new EmailLinkResolver(
                "http://localhost:5173", "", false, props, prodEnv);
        assertThat(prodFallback.homeUrl()).contains("https://holavietnamese.online");
        assertThat(prodFallback.resolveNotificationUrl("/settings"))
                .contains("https://holavietnamese.online/settings");
        assertThat(prodFallback.isLocalDevelopmentOrigin()).isFalse();

        // Secure cookie flag also enforces production URL safety
        EmailLinkResolver secureCookieFallback = new EmailLinkResolver(
                "http://localhost:5173", "", true, props, new MockEnvironment());
        assertThat(secureCookieFallback.homeUrl()).contains("https://holavietnamese.online");

        // Local development keeps http://localhost:5173 links while using public HTTPS logo URL
        EmailLinkResolver localDev = new EmailLinkResolver(
                "http://localhost:5173", "", false, props, new MockEnvironment());
        assertThat(localDev.homeUrl()).contains("http://localhost:5173");
        assertThat(localDev.resolveNotificationUrl("/learn/12"))
                .contains("http://localhost:5173/learn/12");
        assertThat(localDev.resolveLogoUrl())
                .isEqualTo("https://holavietnamese.online/design/hola-vietnamese-logo.png");
        assertThat(localDev.isLocalDevelopmentOrigin()).isTrue();
    }

    // Trường hợp: Dùng JavaMailSender thật nhưng chặn gửi mạng để tạo email production và OTP local.
    // Mong đợi: Hai MIME hợp lệ UTF-8, From/Reply-To/subject và link/logo đúng từng môi trường.
    @Test
    void localAndProductionEmailsSerializeValidUtf8MimeThroughRealJavaMailSender() throws Exception {
        List<MimeMessage> sentMessages = new ArrayList<>();
        List<String> capturedWirePayloads = new ArrayList<>();
        JavaMailSenderImpl sender = new JavaMailSenderImpl() {
            @Override
            protected void doSend(MimeMessage[] mimeMessages, Object[] originalMessages) {
                for (MimeMessage message : mimeMessages) {
                    try {
                        sentMessages.add(message);
                        capturedWirePayloads.add(toRawMimeString(message));
                    } catch (Exception ex) {
                        throw new MailSendException("Failed to serialize MIME payload", ex);
                    }
                }
            }
        };
        sender.setHost("smtp.gmail.com");
        sender.setPort(587);
        sender.setUsername("no-reply@holavietnamese.com");
        sender.setPassword("test-smtp-password");
        sender.setDefaultEncoding("UTF-8");
        Properties mailProps = new Properties();
        mailProps.put("mail.smtp.auth", "true");
        mailProps.put("mail.smtp.starttls.enable", "true");
        mailProps.put("mail.smtp.connectiontimeout", "5000");
        mailProps.put("mail.smtp.timeout", "5000");
        sender.setJavaMailProperties(mailProps);

        EmailProperties prodProps = new EmailProperties();
        prodProps.setEnabled(true);

        // Production environment email
        EmailLinkResolver prodResolver = new EmailLinkResolver(
                "https://holavietnamese.online", "https://holavietnamese.online", true, prodProps, new MockEnvironment());
        EmailService prodService = new EmailService(
                sender,
                new EmailTemplateRenderer(prodResolver, FIXED_CLOCK),
                prodProps,
                true,
                "no-reply@holavietnamese.com",
                "test-smtp-password");

        assertThat(prodService.sendNotification("learner@example.com", "Nguyễn Minh Quân",
                NotificationMessage.standard(
                        "Khóa học mới",
                        "Mời bạn học.",
                        NotificationType.COURSE,
                        "/learn/10").withEnglish(
                        "Course enrollment successful",
                        "You enrolled in \"Vietnamese A1\"."))).isTrue();

        // Local development email
        EmailLinkResolver localResolver = new EmailLinkResolver(
                "http://localhost:5173", "", false, prodProps, new MockEnvironment());
        EmailService localService = new EmailService(
                sender,
                new EmailTemplateRenderer(localResolver, FIXED_CLOCK),
                prodProps,
                true,
                "no-reply@holavietnamese.com",
                "test-smtp-password");

        assertThat(localService.sendRegistrationVerificationOtp("dev-user@example.com", "654321", 10L)).isTrue();

        assertThat(capturedWirePayloads).hasSize(2);
        String prodWire = capturedWirePayloads.get(0);
        assertThat(prodWire)
                .contains("From: HolaVietnamese <no-reply@holavietnamese.com>")
                .contains("Reply-To: support@holavietnamese.online")
                .contains("To: learner@example.com")
                .contains("Subject: HolaVietnamese: Course enrollment successful")
                .contains("multipart/alternative")
                .contains("charset=UTF-8");
        assertThat(sentMessages.get(0).getHeader("Reply-To"))
                .containsExactly("support@holavietnamese.online");
        ExtractedContent prodParts = extractParts(sentMessages.get(0));
        assertThat(prodParts.html())
                .contains("Hello Nguyễn Minh Quân,")
                .contains("https://holavietnamese.online/learn/10")
                .contains("https://holavietnamese.online/design/hola-vietnamese-logo.png")
                .contains("mailto:support@holavietnamese.online")
                .doesNotContain("localhost");

        String localWire = capturedWirePayloads.get(1);
        assertThat(localWire)
                .contains("From: HolaVietnamese <no-reply@holavietnamese.com>")
                .contains("To: dev-user@example.com")
                .contains("Subject: Verify your HolaVietnamese account")
                .contains("multipart/alternative")
                .contains("charset=UTF-8");
        assertThat(sentMessages.get(1).getHeader("Reply-To")).isNull();
        ExtractedContent localParts = extractParts(sentMessages.get(1));
        assertThat(localParts.html())
                .contains("654321")
                .contains("https://holavietnamese.online/design/hola-vietnamese-logo.png")
                .contains("mailto:support@holavietnamese.online")
                .doesNotContain("http://localhost:5173/design/");
    }

    // Trường hợp: Cấu hình email hỗ trợ helpdesk riêng cho cảnh báo đổi mật khẩu.
    // Mong đợi: Footer, Reply-To và bản text dùng helpdesk; From vẫn là tài khoản SMTP.
    @Test
    void centralSupportEmailPropertyOverridesFooterSecurityNoticeAndReplyToWithoutTouchingFrom() throws Exception {
        JavaMailSender sender = mockMailSender();
        EmailProperties props = new EmailProperties();
        props.setEnabled(true);
        EmailLinkResolver resolver = new EmailLinkResolver(
                "https://holavietnamese.online",
                "",
                "helpdesk@holavietnamese.online",
                true,
                props,
                new MockEnvironment());
        EmailTemplateRenderer renderer = new EmailTemplateRenderer(resolver, FIXED_CLOCK);
        EmailService service = new EmailService(
                sender, renderer, props, true, "smtp-account@example.com", "smtp-secret");

        boolean sent = service.sendNotification("learner@example.com", "Lan",
                NotificationMessage.mandatory(
                        "Đổi mật khẩu",
                        "Mật khẩu đã đổi.",
                        NotificationType.SECURITY,
                        "/settings").withEnglish(
                        "Password changed",
                        "Your password was changed."));

        assertThat(sent).isTrue();
        MimeMessage mime = captureSingleSentMime(sender);
        assertThat(mime.getFrom()[0].toString()).contains("smtp-account@example.com");
        assertThat(mime.getHeader("Reply-To")).containsExactly("helpdesk@holavietnamese.online");
        ExtractedContent parts = extractParts(mime);
        assertThat(parts.html())
                .contains("helpdesk@holavietnamese.online")
                .contains("mailto:helpdesk@holavietnamese.online");
        assertThat(parts.plainText()).contains("helpdesk@holavietnamese.online");
    }

    // Trường hợp: Render các nhóm email OTP, học tập, bảo mật, hệ thống và báo cáo;
    // tùy chọn previewDir có thể xuất bản xem trước ra thư mục chỉ định.
    // Mong đợi: Mọi mẫu có subject, HTML và plain text chứa thương hiệu.
    @Test
    void rendersAllEmailGroupsAndExportsBrowserPreviewsWhenRequested() throws Exception {
        EmailProperties previewProps = new EmailProperties();
        String logoOverride = System.getProperty("hola.email.previewLogo", "");
        if (!logoOverride.isBlank()) {
            previewProps.setLogoUrl(logoOverride);
        }
        EmailLinkResolver resolver = new EmailLinkResolver("https://holavietnamese.online", previewProps);
        EmailTemplateRenderer renderer = new EmailTemplateRenderer(resolver, FIXED_CLOCK);

        Map<String, RenderedEmail> samples = new LinkedHashMap<>();
        samples.put("01-otp-verification.html",
                renderer.renderRegistrationVerificationOtp("482913", 10L));
        samples.put("02-otp-password-reset.html",
                renderer.renderPasswordResetOtp("918273", 15L));
        samples.put("03-welcome-verified.html",
                renderer.renderNotification("Nguyễn Minh Quân", NotificationMessage.standard(
                        "Xác minh email thành công",
                        "Chào mừng bạn.",
                        NotificationType.WELCOME,
                        "/onboarding").withEnglish(
                        "Email verified",
                        "Welcome to HolaVietnamese. Set your learning goals to get started.")));
        samples.put("04-learning-course-enrolled.html",
                renderer.renderNotification("Alex Morgan", NotificationMessage.standard(
                        "Đăng ký khóa học",
                        "Nội dung",
                        NotificationType.COURSE,
                        "/learn/12").withEnglish(
                        "Course enrollment successful",
                        "You enrolled in the course \"Vietnamese A1: Everyday Foundations\".")));
        samples.put("05-learning-achievement-badge.html",
                renderer.renderNotification("Trần Thảo Vy", NotificationMessage.standard(
                        "Huy hiệu",
                        "Nội dung",
                        NotificationType.ACHIEVEMENT,
                        "/achievements?badgeId=5").withEnglish(
                        "Badge unlocked: First Steps 🏆",
                        "Congratulations! You earned the \"First Steps\" badge: Complete your first lesson (+50 XP).")));
        samples.put("06-learning-streak-milestone.html",
                renderer.renderNotification("Minh", NotificationMessage.standard(
                        "Chuỗi học tập",
                        "Nội dung",
                        NotificationType.STREAK,
                        "/profile").withEnglish(
                        "7-day learning streak! 🔥",
                        "Excellent! You kept your learning streak for 7 days in a row. Keep it up!")));
        samples.put("07-learning-reminder.html",
                renderer.renderNotification("Alex Morgan", NotificationMessage.standard(
                        "Nhắc học",
                        "Nội dung",
                        NotificationType.LESSON,
                        "/learn/12").withEnglish(
                        "Ready for today's Vietnamese lesson?",
                        "Continue \"Vietnamese A1: Everyday Foundations\" and keep your learning streak going.")));
        samples.put("08-security-password-changed.html",
                renderer.renderNotification("Nguyễn Minh Quân", NotificationMessage.mandatory(
                        "Mật khẩu đã được thay đổi",
                        "Nội dung",
                        NotificationType.SECURITY,
                        "/settings").withEnglish(
                        "Password changed",
                        "Your account password was changed. Contact support immediately if this was not you.")));
        samples.put("09-content-review-creator.html",
                renderer.renderNotification("Lan Hương", NotificationMessage.mandatory(
                        "Khóa học cần chỉnh sửa",
                        "Nội dung",
                        NotificationType.CONTENT_REVIEW,
                        "/content/courses/9").withEnglish(
                        "Course needs changes",
                        "The course \"Survival Vietnamese\" needs changes. Feedback: Please review tone marks in lesson 2 dialogues.")));
        samples.put("10-content-review-admin.html",
                renderer.renderNotification("Admin", NotificationMessage.mandatory(
                        "Yêu cầu duyệt",
                        "Nội dung",
                        NotificationType.CONTENT_REVIEW,
                        "/admin/courses/9").withEnglish(
                        "New course awaiting review",
                        "The course \"Survival Vietnamese\" was submitted for approval.")));
        samples.put("11-system-ai-roleplay.html",
                renderer.renderNotification("Samira", NotificationMessage.standard(
                        "Roleplay",
                        "Nội dung",
                        NotificationType.SYSTEM,
                        "/ai/roleplay/sessions/sess-108").withEnglish(
                        "Conversation practice completed",
                        "You completed the scenario \"Ordering Pho in Hanoi\" with a score of 94/100.")));
        samples.put("12-system-broadcast-no-link.html",
                renderer.renderNotification("Hola Learner", NotificationMessage.standard(
                        "Bảo trì hệ thống",
                        "Thông báo",
                        NotificationType.SYSTEM,
                        null).withEnglish(
                        "Scheduled Platform Maintenance",
                        "HolaVietnamese will undergo brief maintenance on Sunday at 02:00 UTC. All study progress remains saved.")));
        samples.put("13-vocabulary-review-reminder.html",
                renderer.renderNotification("Hannah Lin", NotificationMessage.standard(
                        "Đến giờ ôn tập từ vựng tiếng Việt!",
                        "Bạn có 9 từ vựng đang chờ ôn tập trong Sổ tay từ vựng.",
                        NotificationType.LESSON,
                        "/vocabulary/review").withEnglish(
                        "Time to review your Vietnamese vocabulary!",
                        "You have 9 words ready for spaced-repetition review in your Vocabulary Notebook.")
                        .withEvent(NotificationEventCode.VOCABULARY_REVIEW_REMINDER)
                        .withMetadata(Map.of("dueWords", 9L, "totalWords", 42L, "masteredWords", 18L))));
        samples.put("14-weekly-learning-report.html",
                renderer.renderNotification("David Nguyen", NotificationMessage.standard(
                        "Báo cáo học tập hàng tuần",
                        "Tổng kết học tập",
                        NotificationType.ACHIEVEMENT,
                        "/progress").withEnglish(
                        "Your weekly Vietnamese learning report",
                        "Verified learning summary")
                        .withEvent(NotificationEventCode.WEEKLY_LEARNING_REPORT)
                        .withMetadata(Map.ofEntries(
                                Map.entry("dateRangeLabel", "Nov 30 - Dec 6, 2026"),
                                Map.entry("lessonsCompleted", 6L),
                                Map.entry("coursesCompleted", 1L),
                                Map.entry("newWordsSaved", 14L),
                                Map.entry("vocabReviewTurns", 27L),
                                Map.entry("distinctWordsReviewed", 19L),
                                Map.entry("studySeconds", 5_400L),
                                Map.entry("studyMinutes", 90L),
                                Map.entry("xpEarned", 410L),
                                Map.entry("badgesUnlocked", 2L),
                                Map.entry("streakDays", 7L)))));

        samples.values().forEach(email -> {
            assertThat(email.subject()).isNotBlank();
            assertThat(email.htmlBody()).contains("<!DOCTYPE html>").contains("HolaVietnamese");
            assertThat(email.plainText()).contains("HolaVietnamese");
        });

        String previewDirProp = System.getProperty("hola.email.previewDir", "");
        if (!previewDirProp.isBlank()) {
            Path dir = Path.of(previewDirProp);
            Files.createDirectories(dir);
            StringBuilder index = new StringBuilder("""
                    <!DOCTYPE html>
                    <html lang="en">
                    <head>
                      <meta charset="UTF-8" />
                      <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                      <title>HolaVietnamese Transactional Email Previews</title>
                      <style>
                        body { margin: 0; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Arial, sans-serif; background: #FFFCF7; color: #253044; padding: 32px 20px; }
                        .wrap { max-width: 980px; margin: 0 auto; }
                        h1 { margin: 0 0 8px; font-size: 26px; }
                        p { margin: 0 0 24px; color: #64748B; font-size: 14px; }
                        .grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(290px, 1fr)); gap: 16px; }
                        .card { background: #FFFFFF; border: 1px solid #E8E5DF; border-radius: 14px; padding: 18px; display: flex; flex-direction: column; gap: 10px; }
                        .card strong { font-size: 15px; }
                        .card small { font-size: 12px; color: #64748B; }
                        .card a { align-self: flex-start; display: inline-block; padding: 8px 14px; border-radius: 8px; background: #F97316; color: #FFFFFF; text-decoration: none; font-weight: 700; font-size: 13px; }
                      </style>
                    </head>
                    <body>
                      <div class="wrap">
                        <h1>HolaVietnamese Transactional Email Previews</h1>
                        <p>Generated directly from backend classpath templates using EmailTemplateRenderer.</p>
                        <div class="grid">
                    """);
            for (Map.Entry<String, RenderedEmail> entry : samples.entrySet()) {
                Path targetFile = dir.resolve(entry.getKey());
                String html = entry.getValue().htmlBody();
                if (!logoOverride.isBlank() && html.contains("https://holavietnamese.online/design/hola-vietnamese-logo.png")) {
                    html = html.replace("https://holavietnamese.online/design/hola-vietnamese-logo.png", logoOverride);
                }
                Files.writeString(targetFile, html, StandardCharsets.UTF_8);
                index.append("<div class=\"card\"><strong>")
                        .append(EmailTemplateRenderer.escapeHtml(entry.getValue().subject()))
                        .append("</strong><small>")
                        .append(EmailTemplateRenderer.escapeHtml(entry.getKey()))
                        .append("</small><a href=\"")
                        .append(EmailTemplateRenderer.escapeHtml(entry.getKey()))
                        .append("\" target=\"_blank\">Open Preview</a></div>\n");
            }
            index.append("</div></div></body></html>");
            Files.writeString(dir.resolve("index.html"), index.toString(), StandardCharsets.UTF_8);
        }
    }

    // Trường hợp: Gửi email nhắc ôn một từ trên tổng 15 từ, 6 từ đã thuộc.
    // Mong đợi: MIME có tiêu đề, Reply-To, CTA, số liệu và dạng số ít đúng ở HTML/text.
    @Test
    void vocabularyReminderEmailTemplateRendersCountsPluralizationCtaAndSupportFooter() throws Exception {
        JavaMailSender sender = mockMailSender();
        EmailService service = configuredEmailService(sender, "https://holavietnamese.online");

        boolean sent = service.sendNotification("learner@example.com", "Alex", NotificationMessage.standard(
                "Đến giờ ôn tập từ vựng tiếng Việt!",
                "Bạn có 1 từ vựng đang chờ ôn tập.",
                NotificationType.LESSON,
                "/vocabulary/review").withEnglish(
                "Time to review your Vietnamese vocabulary!",
                "You have 1 word ready for spaced-repetition review in your Vocabulary Notebook.")
                .withEvent(NotificationEventCode.VOCABULARY_REVIEW_REMINDER)
                .withMetadata(Map.of("dueWords", 1L, "totalWords", 15L, "masteredWords", 6L)));

        assertThat(sent).isTrue();
        MimeMessage sentMime = captureSingleSentMime(sender);
        assertThat(sentMime.getSubject()).isEqualTo("Time to review your Vietnamese vocabulary!");
        assertThat(sentMime.getHeader("Reply-To")).containsExactly("support@holavietnamese.online");

        ExtractedContent parts = extractParts(sentMime);
        assertThat(parts.html())
                .contains("Your vocabulary is ready for review")
                .contains("1 word ready now")
                .contains("Due Now")
                .contains("Saved Words")
                .contains("Mastered")
                .contains("Review vocabulary")
                .contains("https://holavietnamese.online/vocabulary/review")
                .contains("support@holavietnamese.online")
                .doesNotContain("<script");
        assertThat(parts.plainText())
                .contains("Due now: 1")
                .contains("Saved words: 15")
                .contains("Mastered words: 6")
                .contains("https://holavietnamese.online/vocabulary/review");
    }

    // Trường hợp: Gửi báo cáo tuần với 4 bài, 75 phút, 11 từ đã ôn và 320 XP.
    // Mong đợi: HTML/text hiển thị đúng 1h 15m, khoảng ngày, điểm và CTA tiến độ.
    @Test
    void weeklyLearningReportTemplateRendersVerifiedStatsAndProgressCta() throws Exception {
        JavaMailSender sender = mockMailSender();
        EmailService service = configuredEmailService(sender, "https://holavietnamese.online");

        boolean sent = service.sendNotification("learner@example.com", "Minh", NotificationMessage.standard(
                "Báo cáo học tập", "Nội dung", NotificationType.ACHIEVEMENT, "/progress")
                .withEnglish("Your weekly Vietnamese learning report", "Weekly progress summary")
                .withEvent(NotificationEventCode.WEEKLY_LEARNING_REPORT)
                .withMetadata(Map.ofEntries(
                        Map.entry("dateRangeLabel", "Dec 28, 2026 - Jan 3, 2027"),
                        Map.entry("lessonsCompleted", 4L),
                        Map.entry("coursesCompleted", 1L),
                        Map.entry("newWordsSaved", 9L),
                        Map.entry("vocabReviewTurns", 16L),
                        Map.entry("distinctWordsReviewed", 11L),
                        Map.entry("studySeconds", 4_500L),
                        Map.entry("studyMinutes", 75L),
                        Map.entry("xpEarned", 320L),
                        Map.entry("badgesUnlocked", 2L),
                        Map.entry("streakDays", 5L))));

        assertThat(sent).isTrue();
        MimeMessage sentMime = captureSingleSentMime(sender);
        assertThat(sentMime.getSubject()).isEqualTo("Your weekly Vietnamese learning report");
        assertThat(sentMime.getHeader("Reply-To")).containsExactly("support@holavietnamese.online");

        ExtractedContent parts = extractParts(sentMime);
        assertThat(parts.html())
                .contains("Your week in Vietnamese")
                .contains("Dec 28, 2026 - Jan 3, 2027")
                .contains("1h 15m")
                .contains("+320")
                .contains("5 days")
                .contains("View my learning progress")
                .contains("https://holavietnamese.online/progress")
                .contains("support@holavietnamese.online")
                .doesNotContain("<script");
        assertThat(parts.plainText())
                .contains("Study time: 1h 15m")
                .contains("Lessons completed: 4")
                .contains("Distinct words reviewed: 11")
                .contains("https://holavietnamese.online/progress");
    }

    private static JavaMailSender mockMailSender() {
        JavaMailSender sender = mock(JavaMailSender.class);
        JavaMailSenderImpl factory = new JavaMailSenderImpl();
        when(sender.createMimeMessage()).thenAnswer(invocation -> factory.createMimeMessage());
        return sender;
    }

    private static EmailService configuredEmailService(JavaMailSender sender, String frontendOrigin) {
        EmailProperties props = new EmailProperties();
        props.setEnabled(true);
        EmailLinkResolver resolver = new EmailLinkResolver(frontendOrigin, props);
        EmailTemplateRenderer renderer = new EmailTemplateRenderer(resolver, FIXED_CLOCK);
        return new EmailService(
                sender, renderer, props, true, "no-reply@holavietnamese.com", "app-secret-value");
    }

    private static MimeMessage captureSingleSentMime(JavaMailSender sender) {
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(captor.capture());
        return captor.getValue();
    }

    private static String toRawMimeString(MimeMessage mimeMessage) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        mimeMessage.writeTo(out);
        return out.toString(StandardCharsets.UTF_8);
    }

    private static ExtractedContent extractParts(MimeMessage message) throws Exception {
        List<String> plains = new ArrayList<>();
        List<String> htmls = new ArrayList<>();
        boolean[] hasAlternative = {false};
        collectPart(message, plains, htmls, hasAlternative);
        return new ExtractedContent(
                String.join("\n", plains),
                String.join("\n", htmls),
                hasAlternative[0]);
    }

    private static void collectPart(
            Part part,
            List<String> plains,
            List<String> htmls,
            boolean[] hasAlternative) throws Exception {
        String contentType = part.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("multipart/alternative")) {
            hasAlternative[0] = true;
        }
        Object content = part.getContent();
        if (content instanceof Multipart multipart) {
            if (multipart.getContentType() != null
                    && multipart.getContentType().toLowerCase().contains("multipart/alternative")) {
                hasAlternative[0] = true;
            }
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart child = multipart.getBodyPart(i);
                collectPart(child, plains, htmls, hasAlternative);
            }
        } else {
            String text = content instanceof String s
                    ? s
                    : new String(part.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (part.isMimeType("text/html")) {
                htmls.add(text);
            } else if (part.isMimeType("text/plain")) {
                plains.add(text);
            }
        }
    }

    private static String extractPreheaderText(String html) {
        int start = html.indexOf("<!-- Preheader");
        int end = html.indexOf("</div>", Math.max(0, start));
        return start >= 0 && end > start ? html.substring(start, end) : "";
    }

    private record ExtractedContent(String plainText, String html, boolean hasAlternativeMultipart) {}
}
