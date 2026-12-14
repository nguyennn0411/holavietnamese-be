/**
 * Dựng nội dung HTML cho các email (OTP, thông báo) theo mẫu của HolaVietnamese.
 */
package com.sep490.backend.modules.auth.service;

import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

/**
 * Composes modular HTML and plain-text transactional emails from classpath templates
 * under {@code templates/email/}, escaping all dynamic text before HTML interpolation.
 */
@Component
public class EmailTemplateRenderer {

    public record RenderedEmail(
            String subject,
            String preheader,
            String htmlBody,
            String plainText,
            String replyTo) {
        public RenderedEmail(String subject, String preheader, String htmlBody, String plainText) {
            this(subject, preheader, htmlBody, plainText, null);
        }
    }

    private static final String TEMPLATE_ROOT = "templates/email/";
    private static final Pattern TEMPLATE_TOKEN = Pattern.compile("\\{\\{\\{([A-Z0-9_]+)\\}\\}\\}|\\{\\{([A-Z0-9_]+)\\}\\}");
    private static final Pattern DECORATIVE_EMOJI = Pattern.compile("[\\p{So}\\uFE0F\\u200D]+");

    private final EmailLinkResolver linkResolver;
    private final Clock clock;
    private final Map<String, String> templateCache = new java.util.concurrent.ConcurrentHashMap<>();

    @Autowired
    public EmailTemplateRenderer(EmailLinkResolver linkResolver, Clock clock) {
        this.linkResolver = linkResolver;
        this.clock = clock == null ? Clock.systemUTC() : clock;
    }

    public EmailTemplateRenderer(EmailLinkResolver linkResolver) {
        this(linkResolver, Clock.systemUTC());
    }

    /** Email OTP đăng ký. */
    public RenderedEmail renderRegistrationVerificationOtp(String otp, long expiryMinutes) {
        String safeOtp = sanitizeSingleLine(otp);
        String subject = "Verify your HolaVietnamese account";
        String preheader = "Confirm your email address to finish creating your HolaVietnamese account.";
        String expiryText = "Valid for " + expiryMinutes + (expiryMinutes == 1 ? " minute" : " minutes");

        String otpBlock = renderComponent("components/otp-block.html", Map.of(
                "OTP_LABEL", "Verification code",
                "OTP_CODE", safeOtp,
                "EXPIRY_TEXT", expiryText), Map.of());

        String securityNotice = renderComponent("components/security-notice.html", Map.of(
                "NOTICE_ACCENT", "#F97316",
                "NOTICE_TITLE", "Keep this code private",
                "NOTICE_BODY", "Never share your verification code with anyone. HolaVietnamese will never ask you for it by email, phone, or message."),
                Map.of());

        String content = renderComponent("otp-verification.html", Map.of(), Map.of(
                "OTP_BLOCK", otpBlock,
                "SECURITY_NOTICE", securityNotice));

        String html = wrapLayout(subject, preheader, "Verification", content);
        String plain = String.join("\n",
                "HolaVietnamese - Verify your email",
                "",
                "Welcome to HolaVietnamese! Please enter the 6-digit verification code below on the verification screen to activate your account:",
                "",
                "Verification code: " + safeOtp,
                expiryText + ".",
                "",
                "Keep this code private: never share your verification code with anyone.",
                "If you did not create a HolaVietnamese account, you can safely ignore this email.",
                "",
                footerPlainText());

        return new RenderedEmail(subject, preheader, html, plain);
    }

    /** Email OTP đặt lại mật khẩu. */
    public RenderedEmail renderPasswordResetOtp(String otp, long expiryMinutes) {
        String safeOtp = sanitizeSingleLine(otp);
        String subject = "Reset your HolaVietnamese password";
        String preheader = "Enter this code on HolaVietnamese to choose a new password.";
        String expiryText = "Valid for " + expiryMinutes + (expiryMinutes == 1 ? " minute" : " minutes");
        String supportEmail = linkResolver.supportEmail();

        String otpBlock = renderComponent("components/otp-block.html", Map.of(
                "OTP_LABEL", "Password reset code",
                "OTP_CODE", safeOtp,
                "EXPIRY_TEXT", expiryText), Map.of());

        String securityNotice = renderComponent("components/security-notice.html", Map.of(
                "NOTICE_ACCENT", "#F97316",
                "NOTICE_TITLE", "Security reminder",
                "NOTICE_BODY", "Never share this code with anyone. If you did not request a password reset, contact support at "
                        + supportEmail + "."),
                Map.of());

        String content = renderComponent("otp-password-reset.html", Map.of(), Map.of(
                "OTP_BLOCK", otpBlock,
                "SECURITY_NOTICE", securityNotice));

        String html = wrapLayout(subject, preheader, "Account Security", content);
        String plain = String.join("\n",
                "HolaVietnamese - Reset your password",
                "",
                "We received a request to reset the password for your HolaVietnamese account. Enter this 6-digit code to continue:",
                "",
                "Password reset code: " + safeOtp,
                expiryText + ".",
                "",
                "Security reminder: never share this code with anyone.",
                "If you did not request a password reset, ignore this email. Contact support at " + supportEmail + " if you need help.",
                "",
                footerPlainText());

        return new RenderedEmail(subject, preheader, html, plain);
    }

    /** Email thông báo. */
    public RenderedEmail renderNotification(String recipientName, NotificationMessage notification) {
        String rawTitle = normalizeBrandSpacing(stripDecorativeEmojis(notification.titleFor(true)));
        String rawMessage = normalizeBrandSpacing(stripDecorativeEmojis(notification.messageFor(true)));
        String title = rawTitle.isBlank() ? "Notification from HolaVietnamese" : rawTitle;
        String message = rawMessage.isBlank() ? title : rawMessage;
        String greeting = buildGreeting(recipientName);
        String resolvedLink = notification.linkUrl();
        if (resolvedLink == null || resolvedLink.isBlank()) {
            if (notification.eventCode() == NotificationEventCode.VOCABULARY_REVIEW_REMINDER) {
                resolvedLink = "/vocabulary/review";
            } else if (notification.eventCode() == NotificationEventCode.WEEKLY_LEARNING_REPORT) {
                resolvedLink = "/progress";
            }
        }
        Optional<String> ctaUrl = linkResolver.resolveNotificationUrl(resolvedLink);

        if (notification.eventCode() == NotificationEventCode.VOCABULARY_REVIEW_REMINDER) {
            return renderVocabularyReminder(greeting, message, notification.metadata(), ctaUrl);
        }
        if (notification.eventCode() == NotificationEventCode.WEEKLY_LEARNING_REPORT) {
            return renderWeeklyReport(greeting, notification.metadata(), ctaUrl);
        }

        return switch (notification.type()) {
            case WELCOME -> renderWelcome(title, message, greeting, notification.linkUrl(), ctaUrl);
            case SECURITY -> renderSecurity(title, message, greeting, ctaUrl);
            case CONTENT_REVIEW -> renderContentReview(title, message, greeting, notification.linkUrl(), ctaUrl);
            case COURSE, LESSON, QUIZ, ACHIEVEMENT, STREAK ->
                    renderLearning(notification.type(), title, message, greeting, notification.linkUrl(), ctaUrl);
            case SYSTEM -> renderSystem(title, message, greeting, notification.linkUrl(), ctaUrl);
        };
    }

    private RenderedEmail renderWelcome(
            String title,
            String message,
            String greeting,
            String rawLinkUrl,
            Optional<String> ctaUrl) {
        String subject = sanitizeHeader(title.toLowerCase(Locale.ROOT).contains("welcome")
                ? title
                : "Welcome to HolaVietnamese - " + title);
        String ctaLabel = resolveWelcomeCtaLabel(rawLinkUrl);
        String ctaBlock = renderCtaIfPresent(ctaUrl, ctaLabel);

        String content = renderComponent("welcome.html", Map.of(
                "HEADING", title,
                "GREETING", greeting,
                "BODY_PARAGRAPH", message), Map.of(
                "CTA_BLOCK", ctaBlock));

        String html = wrapLayout(subject, message, "Welcome", content);
        String plain = buildStandardPlainText(title, greeting, message, ctaLabel, ctaUrl);
        return new RenderedEmail(subject, message, html, plain, linkResolver.supportEmail());
    }

    private RenderedEmail renderLearning(
            NotificationType type,
            String title,
            String message,
            String greeting,
            String rawLinkUrl,
            Optional<String> ctaUrl) {
        String subject = sanitizeHeader("HolaVietnamese: " + title);
        String categoryLabel = switch (type) {
            case COURSE -> "Learning Path";
            case LESSON -> "Lesson Update";
            case QUIZ -> "Quiz Result";
            case ACHIEVEMENT -> "Achievement";
            case STREAK -> "Learning Streak";
            default -> "Learning";
        };
        String detailLabel = switch (type) {
            case COURSE -> "Course & Path Update";
            case LESSON -> "Lesson & Study Reminder";
            case QUIZ -> "Quiz Progress";
            case ACHIEVEMENT -> "Milestone Reached";
            case STREAK -> "Daily Streak";
            default -> "Learning Update";
        };
        String accent = switch (type) {
            case ACHIEVEMENT -> "#22A06B";
            case QUIZ -> "#3B82F6";
            case STREAK -> "#F59E0B";
            default -> "#F97316";
        };
        String ctaLabel = resolveLearningCtaLabel(type, rawLinkUrl);
        String detailBox = renderDetailBox(detailLabel, title, message, accent, accent);
        String ctaBlock = renderCtaIfPresent(ctaUrl, ctaLabel);

        String content = renderComponent("learning-notification.html", Map.of(
                "HEADING", title,
                "GREETING", greeting), Map.of(
                "DETAIL_BOX", detailBox,
                "CTA_BLOCK", ctaBlock));

        String html = wrapLayout(subject, message, categoryLabel, content);
        String plain = buildStandardPlainText(title, greeting, message, ctaLabel, ctaUrl);
        return new RenderedEmail(subject, message, html, plain, linkResolver.supportEmail());
    }

    private RenderedEmail renderSecurity(
            String title,
            String message,
            String greeting,
            Optional<String> ctaUrl) {
        String subject = sanitizeHeader("HolaVietnamese Security Alert: " + title);
        String supportEmail = linkResolver.supportEmail();
        String ctaLabel = "Review Account Settings";

        String detailBox = renderDetailBox(
                "Account Security Notice", title, message, "#F97316", "#C2410C");
        String ctaBlock = renderCtaIfPresent(ctaUrl, ctaLabel);
        String securityNotice = renderComponent("components/security-notice.html", Map.of(
                "NOTICE_ACCENT", "#DA251D",
                "NOTICE_TITLE", "Did not recognize this activity?",
                "NOTICE_BODY", "Contact support immediately at " + supportEmail
                        + " so we can review your account."),
                Map.of());

        String content = renderComponent("security-alert.html", Map.of(
                "HEADING", title,
                "GREETING", greeting), Map.of(
                "DETAIL_BOX", detailBox,
                "CTA_BLOCK", ctaBlock,
                "SECURITY_NOTICE", securityNotice));

        String html = wrapLayout(subject, message, "Security Alert", content);
        String plain = buildStandardPlainText(
                title,
                greeting,
                message + "\n\nIf you did not authorize this change, contact support immediately at " + supportEmail + ".",
                ctaLabel,
                ctaUrl);
        return new RenderedEmail(subject, message, html, plain, linkResolver.supportEmail());
    }

    private RenderedEmail renderContentReview(
            String title,
            String message,
            String greeting,
            String rawLinkUrl,
            Optional<String> ctaUrl) {
        String subject = sanitizeHeader("HolaVietnamese Editorial Workflow: " + title);
        String lower = (title + " " + message).toLowerCase(Locale.ROOT);
        String statusLabel;
        String accent;
        if (lower.contains("reject") || lower.contains("needs changes") || lower.contains("từ chối") || lower.contains("chỉnh sửa")) {
            statusLabel = "Needs Changes";
            accent = "#DA251D";
        } else if (lower.contains("approved") || lower.contains("unlocked") || lower.contains("phê duyệt") || lower.contains("được duyệt")) {
            statusLabel = "Approved";
            accent = "#22A06B";
        } else {
            statusLabel = "Pending Review";
            accent = "#F59E0B";
        }
        String ctaLabel = resolveReviewCtaLabel(rawLinkUrl);
        String detailBox = renderDetailBox(statusLabel, title, message, accent, accent);
        String ctaBlock = renderCtaIfPresent(ctaUrl, ctaLabel);

        String content = renderComponent("content-review.html", Map.of(
                "HEADING", title,
                "GREETING", greeting), Map.of(
                "DETAIL_BOX", detailBox,
                "CTA_BLOCK", ctaBlock));

        String html = wrapLayout(subject, message, "Content Review", content);
        String plain = buildStandardPlainText(title, greeting, message, ctaLabel, ctaUrl);
        return new RenderedEmail(subject, message, html, plain, linkResolver.supportEmail());
    }

    private RenderedEmail renderSystem(
            String title,
            String message,
            String greeting,
            String rawLinkUrl,
            Optional<String> ctaUrl) {
        boolean isAiRoleplay = rawLinkUrl != null && rawLinkUrl.contains("/ai/");
        String categoryLabel = isAiRoleplay ? "AI Roleplay" : "System Notice";
        String detailLabel = isAiRoleplay ? "Conversation Practice" : "Announcement";
        String accent = isAiRoleplay ? "#3B82F6" : "#F97316";
        String ctaLabel = isAiRoleplay ? "View Session Result" : "View Details";
        String subject = sanitizeHeader("HolaVietnamese: " + title);

        String detailBox = renderDetailBox(detailLabel, title, message, accent, isAiRoleplay ? "#3B82F6" : "#C2410C");
        String ctaBlock = renderCtaIfPresent(ctaUrl, ctaLabel);

        String content = renderComponent("system-notification.html", Map.of(
                "HEADING", title,
                "GREETING", greeting), Map.of(
                "DETAIL_BOX", detailBox,
                "CTA_BLOCK", ctaBlock));

        String html = wrapLayout(subject, message, categoryLabel, content);
        String plain = buildStandardPlainText(title, greeting, message, ctaLabel, ctaUrl);
        return new RenderedEmail(subject, message, html, plain, linkResolver.supportEmail());
    }

    private RenderedEmail renderVocabularyReminder(
            String greeting,
            String fallbackMessage,
            Map<String, Object> metadata,
            Optional<String> ctaUrl) {
        long dueWords = Math.max(1L, readMetric(metadata, "dueWords", 1L));
        long totalWords = Math.max(dueWords, readMetric(metadata, "totalWords", dueWords));
        long masteredWords = Math.max(0L, Math.min(totalWords, readMetric(metadata, "masteredWords", 0L)));

        String subject = "Time to review your Vietnamese vocabulary!";
        String heading = "Your vocabulary is ready for review";
        String noun = dueWords == 1L ? "word" : "words";
        String verb = dueWords == 1L ? "is" : "are";
        String dueHeadline = dueWords + " " + noun + " ready now";
        String introParagraph = fallbackMessage != null && !fallbackMessage.isBlank()
                ? fallbackMessage
                : "You have " + dueWords + " " + noun + " waiting in your Vocabulary Notebook.";
        String dueNote = "You have saved " + totalWords + " " + (totalWords == 1L ? "word" : "words")
                + " so far, with " + masteredWords + " mastered.";
        String preheader = dueWords + " " + noun + " " + verb + " ready for spaced-repetition review.";
        String ctaLabel = "Review vocabulary";
        String ctaBlock = renderCtaIfPresent(ctaUrl, ctaLabel);

        String content = renderComponent("vocabulary-reminder.html", Map.of(
                "HEADING", heading,
                "GREETING", greeting,
                "INTRO_PARAGRAPH", introParagraph,
                "DUE_HEADLINE", dueHeadline,
                "DUE_NOTE", dueNote,
                "DUE_COUNT", String.valueOf(dueWords),
                "TOTAL_COUNT", String.valueOf(totalWords),
                "MASTERED_COUNT", String.valueOf(masteredWords)), Map.of(
                "CTA_BLOCK", ctaBlock));

        String html = wrapLayout(subject, preheader, "Vocabulary Review", content);
        String bodyText = introParagraph + "\n\n"
                + "Due now: " + dueWords + "\n"
                + "Saved words: " + totalWords + "\n"
                + "Mastered words: " + masteredWords;
        String plain = buildStandardPlainText(heading, greeting, bodyText, ctaLabel, ctaUrl);
        return new RenderedEmail(subject, preheader, html, plain, linkResolver.supportEmail());
    }

    private RenderedEmail renderWeeklyReport(
            String greeting,
            Map<String, Object> metadata,
            Optional<String> ctaUrl) {
        String dateRange = readTextMetric(metadata, "dateRangeLabel", "Last week");
        long lessonsCompleted = Math.max(0L, readMetric(metadata, "lessonsCompleted", 0L));
        long coursesCompleted = Math.max(0L, readMetric(metadata, "coursesCompleted", 0L));
        long newWordsSaved = Math.max(0L, readMetric(metadata, "newWordsSaved", 0L));
        long vocabReviewTurns = Math.max(0L, readMetric(metadata, "vocabReviewTurns", 0L));
        long distinctWordsReviewed = Math.max(0L, readMetric(metadata, "distinctWordsReviewed", 0L));
        long studySeconds = Math.max(0L, readMetric(metadata, "studySeconds", 0L));
        long studyMinutesFallback = Math.max(0L, readMetric(metadata, "studyMinutes", 0L));
        long xpEarned = Math.max(0L, readMetric(metadata, "xpEarned", 0L));
        long badgesUnlocked = Math.max(0L, readMetric(metadata, "badgesUnlocked", 0L));
        long streakDays = Math.max(0L, readMetric(metadata, "streakDays", 0L));

        String studyTimeLabel = formatStudyTime(studySeconds, studyMinutesFallback);
        String streakLabel = streakDays + (streakDays == 1L ? " day" : " days");
        String highlightSummary = studyTimeLabel + " studied · +" + xpEarned + " XP earned";

        String subject = "Your weekly Vietnamese learning report";
        String heading = "Your week in Vietnamese";
        String preheader = "Weekly progress (" + dateRange + "): " + highlightSummary + ".";
        String ctaLabel = "View my learning progress";
        String ctaBlock = renderCtaIfPresent(ctaUrl, ctaLabel);

        String content = renderComponent("weekly-report.html", Map.ofEntries(
                Map.entry("HEADING", heading),
                Map.entry("GREETING", greeting),
                Map.entry("DATE_RANGE", dateRange),
                Map.entry("HIGHLIGHT_SUMMARY", highlightSummary),
                Map.entry("STUDY_TIME", studyTimeLabel),
                Map.entry("LESSONS_COMPLETED", String.valueOf(lessonsCompleted)),
                Map.entry("COURSES_COMPLETED", String.valueOf(coursesCompleted)),
                Map.entry("XP_EARNED", String.valueOf(xpEarned)),
                Map.entry("STREAK_LABEL", streakLabel),
                Map.entry("BADGES_UNLOCKED", String.valueOf(badgesUnlocked)),
                Map.entry("NEW_WORDS_SAVED", String.valueOf(newWordsSaved)),
                Map.entry("VOCAB_REVIEW_TURNS", String.valueOf(vocabReviewTurns)),
                Map.entry("DISTINCT_WORDS_REVIEWED", String.valueOf(distinctWordsReviewed))), Map.of(
                "CTA_BLOCK", ctaBlock));

        String html = wrapLayout(subject, preheader, "Weekly Report", content);
        String bodyText = "Period: " + dateRange + "\n\n"
                + "Study time: " + studyTimeLabel + "\n"
                + "Lessons completed: " + lessonsCompleted + "\n"
                + "Courses completed: " + coursesCompleted + "\n"
                + "XP earned: +" + xpEarned + "\n"
                + "Current streak: " + streakLabel + "\n"
                + "New badges: " + badgesUnlocked + "\n"
                + "New words saved: " + newWordsSaved + "\n"
                + "Vocabulary review turns: " + vocabReviewTurns + "\n"
                + "Distinct words reviewed: " + distinctWordsReviewed;
        String plain = buildStandardPlainText(heading, greeting, bodyText, ctaLabel, ctaUrl);
        return new RenderedEmail(subject, preheader, html, plain, linkResolver.supportEmail());
    }

    private static String formatStudyTime(long studySeconds, long fallbackMinutes) {
        if (studySeconds > 0L && studySeconds < 60L) {
            return "<1 min";
        }
        long minutes = studySeconds > 0L ? Math.round(studySeconds / 60.0) : fallbackMinutes;
        if (minutes <= 0L) {
            return "0 min";
        }
        if (minutes < 60L) {
            return minutes + " min";
        }
        long hours = minutes / 60L;
        long rem = minutes % 60L;
        return rem == 0L ? hours + "h" : hours + "h " + rem + "m";
    }

    private static String readTextMetric(Map<String, Object> metadata, String key, String defaultValue) {
        if (metadata == null || metadata.get(key) == null) {
            return defaultValue;
        }
        String text = String.valueOf(metadata.get(key)).trim();
        return text.isBlank() ? defaultValue : text;
    }

    private static long readMetric(Map<String, Object> metadata, String key, long defaultValue) {
        if (metadata == null || !metadata.containsKey(key) || metadata.get(key) == null) {
            return defaultValue;
        }
        Object raw = metadata.get(key);
        if (raw instanceof Number num) {
            return num.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(raw).trim());
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    private String wrapLayout(String subject, String preheader, String categoryLabel, String bodyHtml) {
        Optional<String> homeUrl = linkResolver.homeUrl();
        String logoUrl = linkResolver.resolveLogoUrl();
        String imgHtml = "<img src=\"" + escapeHtml(logoUrl)
                + "\" alt=\"HolaVietnamese\" width=\"146\" height=\"60\" style=\"display:block;border:0;outline:none;text-decoration:none;width:146px;max-width:100%;height:auto;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,'Helvetica Neue',Arial,sans-serif;font-size:20px;font-weight:800;line-height:28px;color:#253044;\" />";
        String brandLogoHtml = homeUrl
                .map(url -> "<a href=\"" + escapeHtml(url)
                        + "\" target=\"_blank\" rel=\"noopener noreferrer\" style=\"text-decoration:none;color:#253044;display:inline-block;\">"
                        + imgHtml + "</a>")
                .orElse(imgHtml);

        String homeLinkHtml = homeUrl
                .map(url -> "<a href=\"" + escapeHtml(url)
                        + "\" target=\"_blank\" rel=\"noopener noreferrer\" style=\"color:#C2410C;text-decoration:underline;\">Open HolaVietnamese</a> &nbsp;&middot;&nbsp; ")
                .orElse("");

        String header = renderComponent("components/header.html", Map.of(
                "CATEGORY_LABEL", categoryLabel), Map.of(
                "BRAND_LOGO_HTML", brandLogoHtml));

        String footer = renderComponent("components/footer.html", Map.of(
                "SUPPORT_EMAIL", linkResolver.supportEmail(),
                "YEAR", String.valueOf(Year.now(clock).getValue())), Map.of(
                "HOME_LINK_HTML", homeLinkHtml));

        return renderComponent("layout.html", Map.of(
                "SUBJECT", sanitizeHeader(subject),
                "PREHEADER", sanitizeSingleLine(preheader)), Map.of(
                "HEADER", header,
                "CONTENT", bodyHtml,
                "FOOTER", footer));
    }

    private String renderDetailBox(
            String label, String heading, String bodyText, String accent, String labelColor) {
        String bodyHtml = toEscapedHtmlParagraphs(bodyText);
        return renderComponent("components/detail-box.html", Map.of(
                "DETAIL_LABEL", label,
                "DETAIL_HEADING", heading,
                "DETAIL_ACCENT", accent,
                "DETAIL_LABEL_COLOR", labelColor), Map.of(
                "DETAIL_BODY_HTML", bodyHtml));
    }

    private String renderCtaIfPresent(Optional<String> ctaUrl, String ctaLabel) {
        if (ctaUrl.isEmpty()) {
            return "";
        }
        return renderComponent("components/cta-button.html", Map.of(
                "CTA_URL", ctaUrl.get(),
                "CTA_LABEL", ctaLabel), Map.of());
    }

    private String renderComponent(
            String relativePath,
            Map<String, String> escapedVars,
            Map<String, String> trustedRawSlots) {
        String template = loadTemplate(relativePath);
        Matcher matcher = TEMPLATE_TOKEN.matcher(template);
        StringBuilder out = new StringBuilder(template.length() + 128);
        while (matcher.find()) {
            String rawKey = matcher.group(1);
            String escapedKey = matcher.group(2);
            String replacement;
            if (rawKey != null) {
                if (trustedRawSlots == null || !trustedRawSlots.containsKey(rawKey)) {
                    throw new IllegalStateException(
                            "Missing raw slot {{{" + rawKey + "}}} in template " + relativePath);
                }
                replacement = trustedRawSlots.get(rawKey) == null ? "" : trustedRawSlots.get(rawKey);
            } else {
                if (escapedVars == null || !escapedVars.containsKey(escapedKey)) {
                    throw new IllegalStateException(
                            "Missing template variable {{" + escapedKey + "}} in template " + relativePath);
                }
                replacement = escapeHtml(escapedVars.get(escapedKey));
            }
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    private String loadTemplate(String relativePath) {
        return templateCache.computeIfAbsent(relativePath, path -> {
            String resourcePath = TEMPLATE_ROOT + path;
            try (InputStream in = EmailTemplateRenderer.class.getClassLoader().getResourceAsStream(resourcePath)) {
                if (in == null) {
                    throw new IllegalStateException("Missing email template on classpath: " + resourcePath);
                }
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException ex) {
                throw new IllegalStateException("Unable to load email template: " + resourcePath, ex);
            }
        });
    }

    private String buildStandardPlainText(
            String title,
            String greeting,
            String message,
            String ctaLabel,
            Optional<String> ctaUrl) {
        StringBuilder sb = new StringBuilder();
        sb.append("HolaVietnamese - ").append(title).append("\n\n");
        sb.append(greeting).append("\n\n");
        sb.append(message).append("\n");
        ctaUrl.ifPresent(url -> sb.append("\n").append(ctaLabel).append(": ").append(url).append("\n"));
        sb.append("\n").append(footerPlainText());
        return sb.toString();
    }

    private String footerPlainText() {
        StringBuilder sb = new StringBuilder();
        sb.append("---\n");
        sb.append("HolaVietnamese · Learn Vietnamese through culture and real-life conversation.\n");
        linkResolver.homeUrl().ifPresent(url -> sb.append("Website: ").append(url).append("\n"));
        sb.append("Support: ").append(linkResolver.supportEmail());
        return sb.toString();
    }

    private static String resolveWelcomeCtaLabel(String linkUrl) {
        if (linkUrl != null && linkUrl.contains("/learning-path")) {
            return "Open Learning Path";
        }
        if (linkUrl != null && linkUrl.contains("/onboarding")) {
            return "Complete Onboarding";
        }
        return "Get Started";
    }

    private static String resolveLearningCtaLabel(NotificationType type, String linkUrl) {
        if (linkUrl != null) {
            if (linkUrl.contains("/learning-path")) return "Open Learning Path";
            if (linkUrl.contains("/achievements")) return "View Achievements";
            if (linkUrl.contains("/profile")) return "View Your Progress";
            if (linkUrl.contains("/lesson/")) return "Continue Lesson";
            if (linkUrl.contains("/learn/")) return "Continue Course";
            if (linkUrl.contains("/quizzes/")) return "Open Quiz";
        }
        return switch (type) {
            case ACHIEVEMENT -> "View Achievements";
            case QUIZ -> "Review Quiz";
            case STREAK -> "View Streak";
            default -> "Continue Learning";
        };
    }

    private static String resolveReviewCtaLabel(String linkUrl) {
        if (linkUrl != null && linkUrl.startsWith("/admin/")) {
            return "Open Admin Review";
        }
        if (linkUrl != null && linkUrl.startsWith("/content/")) {
            return "Open Content Workspace";
        }
        return "Open Workspace";
    }

    private static String buildGreeting(String recipientName) {
        String cleaned = recipientName == null ? "" : sanitizeSingleLine(recipientName);
        if (cleaned.isBlank()) {
            return "Hello,";
        }
        return "Hello " + cleaned + ",";
    }

    private static String toEscapedHtmlParagraphs(String text) {
        String normalized = stripControlCharsKeepNewlines(text == null ? "" : text);
        return escapeHtml(normalized).replace("\n", "<br />");
    }

    /** Thoát ký tự HTML. */
    public static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = stripControlCharsKeepNewlines(value);
        return HtmlUtils.htmlEscape(sanitized, StandardCharsets.UTF_8.name());
    }

    /** Làm sạch tiêu đề email. */
    public static String sanitizeHeader(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        boolean prevSpace = false;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\r' || ch == '\n' || ch < 0x20 || ch == 0x7F) {
                if (!prevSpace && !sb.isEmpty()) {
                    sb.append(' ');
                    prevSpace = true;
                }
            } else if (Character.isWhitespace(ch)) {
                if (!prevSpace && !sb.isEmpty()) {
                    sb.append(' ');
                    prevSpace = true;
                }
            } else {
                sb.append(ch);
                prevSpace = false;
            }
        }
        return sb.toString().trim();
    }

    private static String sanitizeSingleLine(String value) {
        return sanitizeHeader(value);
    }

    private static String stripControlCharsKeepNewlines(String value) {
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\r') {
                continue;
            }
            if (ch == '\n' || ch == '\t' || (ch >= 0x20 && ch != 0x7F)) {
                sb.append(ch == '\t' ? ' ' : ch);
            }
        }
        return sb.toString().trim();
    }

    private static String stripDecorativeEmojis(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return DECORATIVE_EMOJI.matcher(value).replaceAll("").replaceAll("\\s{2,}", " ").trim();
    }

    private static String normalizeBrandSpacing(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.replace("Hola Vietnamese", "HolaVietnamese");
    }
}
