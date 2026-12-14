package com.sep490.backend.modules.auth.service;

import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.modules.auth.service.EmailTemplateRenderer.RenderedEmail;
import jakarta.mail.MessagingException;
import jakarta.mail.SendFailedException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Gửi email (OTP đặt lại mật khẩu, OTP đăng ký, thông báo).
 */
@Service
@Slf4j
public class EmailService {

    static final long DEFAULT_PASSWORD_RESET_OTP_EXPIRY_MINUTES = 15L;

    private final JavaMailSender mailSender;
    private final EmailTemplateRenderer templateRenderer;
    private final EmailProperties emailProperties;
    private final boolean mailEnabled;
    private final String mailUsername;
    private final String mailPassword;

    @Autowired
    public EmailService(
            JavaMailSender mailSender,
            EmailTemplateRenderer templateRenderer,
            EmailProperties emailProperties,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${spring.mail.username:}") String mailUsername,
            @Value("${spring.mail.password:}") String mailPassword) {
        this.mailSender = mailSender;
        this.templateRenderer = templateRenderer;
        this.emailProperties = emailProperties == null ? new EmailProperties() : emailProperties;
        this.mailEnabled = mailEnabled;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
    }

    /** Gửi OTP đặt lại mật khẩu. */
    public boolean sendPasswordResetOtp(String to, String otp) {
        return sendPasswordResetOtp(to, otp, DEFAULT_PASSWORD_RESET_OTP_EXPIRY_MINUTES);
    }

    public boolean sendPasswordResetOtp(String to, String otp, long expiryMinutes) {
        String recipient = sanitizeEmailAddress(to);
        if (recipient == null) {
            return false;
        }
        if (!isConfigured()) {
            log.warn("Mail is not configured; password reset OTP email for [{}] was not sent", recipient);
            return false;
        }

        RenderedEmail rendered = templateRenderer.renderPasswordResetOtp(otp, expiryMinutes);
        try {
            sendHtmlEmail(recipient, rendered);
            return true;
        } catch (MessagingException | UnsupportedEncodingException | RuntimeException e) {
            log.error("Could not send password reset OTP email to [{}]: {}", recipient, e.getMessage());
            return false;
        }
    }

    /** Gửi OTP xác minh đăng ký. */
    public boolean sendRegistrationVerificationOtp(String to, String otp, long expiryMinutes) {
        String recipient = sanitizeEmailAddress(to);
        if (recipient == null) {
            return false;
        }
        if (!isConfigured()) {
            log.warn("Mail is not configured; registration verification OTP email for [{}] was not sent", recipient);
            return false;
        }

        RenderedEmail rendered = templateRenderer.renderRegistrationVerificationOtp(otp, expiryMinutes);
        try {
            sendHtmlEmail(recipient, rendered);
            return true;
        } catch (MessagingException | UnsupportedEncodingException | RuntimeException e) {
            log.error("Could not send registration verification OTP email to [{}]: {}", recipient, e.getMessage());
            return false;
        }
    }

    /** Structured outcome distinguishing transient SMTP failures from permanent rejections. */
    public record DeliveryResult(
            boolean sent,
            boolean permanentFailure,
            String errorCode,
            String errorMessage) {

        public static DeliveryResult ok() {
            return new DeliveryResult(true, false, null, null);
        }

        public static DeliveryResult permanent(String errorCode, String errorMessage) {
            return new DeliveryResult(false, true, errorCode, errorMessage);
        }

        public static DeliveryResult transientFailure(String errorCode, String errorMessage) {
            return new DeliveryResult(false, false, errorCode, errorMessage);
        }
    }

    /** Notification emails are always rendered in English with UTF-8 HTML + plain-text fallback. */
    public boolean sendNotification(String to, String recipientName, NotificationMessage notification) {
        if (notification == null) {
            return false;
        }
        String recipient = sanitizeEmailAddress(to);
        if (recipient == null) {
            return false;
        }
        if (!isConfigured()) {
            log.debug("Mail is not configured; notification email to [{}] was not sent", maskEmail(recipient));
            return false;
        }

        RenderedEmail rendered = templateRenderer.renderNotification(recipientName, notification);
        try {
            sendHtmlEmail(recipient, rendered);
            return true;
        } catch (MessagingException | UnsupportedEncodingException | RuntimeException e) {
            log.warn("Could not send notification email to [{}]: {}", recipient, e.getMessage());
            return false;
        }
    }

    /**
     * Renders and sends a notification email synchronously, classifying failures into transient
     * (retryable with backoff) vs permanent (dead-letter immediately).
     */
    public DeliveryResult deliverNotification(String to, String recipientName, NotificationMessage notification) {
        if (notification == null) {
            return DeliveryResult.permanent("MISSING_PAYLOAD", "Notification payload is null");
        }
        String recipient = sanitizeEmailAddress(to);
        if (!isValidEmailAddress(recipient)) {
            return DeliveryResult.permanent("INVALID_EMAIL", "Recipient email address is invalid");
        }
        if (!isConfigured()) {
            return DeliveryResult.transientFailure("MAIL_NOT_CONFIGURED", "Mail transport is not enabled or configured");
        }

        RenderedEmail rendered;
        try {
            rendered = templateRenderer.renderNotification(recipientName, notification);
        } catch (RuntimeException e) {
            return DeliveryResult.permanent("TEMPLATE_RENDER_ERROR", summarizeError(e));
        }

        try {
            sendHtmlEmail(recipient, rendered);
            return DeliveryResult.ok();
        } catch (MessagingException | UnsupportedEncodingException | RuntimeException e) {
            DeliveryResult classified = classifySendFailure(e);
            log.warn(
                    "Email delivery failed ({}) for [{}]: {}",
                    classified.errorCode(),
                    maskEmail(recipient),
                    classified.errorMessage());
            return classified;
        }
    }

    /** Đã cấu hình gửi email chưa. */
    public boolean isConfigured() {
        return mailEnabled
                && mailUsername != null
                && !mailUsername.isBlank()
                && mailPassword != null
                && !mailPassword.isBlank();
    }

    private void sendHtmlEmail(String recipient, RenderedEmail rendered)
            throws MessagingException, UnsupportedEncodingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(
                mimeMessage,
                MimeMessageHelper.MULTIPART_MODE_RELATED,
                StandardCharsets.UTF_8.name());

        String senderAddress = mailUsername.trim();
        String senderName = EmailTemplateRenderer.sanitizeHeader(emailProperties.getSenderName());
        if (senderName.isBlank()) {
            helper.setFrom(senderAddress);
        } else {
            helper.setFrom(senderAddress, senderName);
        }
        helper.setTo(recipient);
        String replyTo = sanitizeEmailAddress(rendered.replyTo());
        if (replyTo != null) {
            helper.setReplyTo(replyTo);
        }
        helper.setSubject(EmailTemplateRenderer.sanitizeHeader(rendered.subject()));
        helper.setText(rendered.plainText(), rendered.htmlBody());
        mimeMessage.saveChanges();

        mailSender.send(mimeMessage);
    }

    private static String sanitizeEmailAddress(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        String trimmed = email.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (ch == '\r' || ch == '\n' || ch < 0x20 || ch == 0x7F || Character.isWhitespace(ch)) {
                return null;
            }
        }
        return trimmed;
    }

    /** Che bớt email khi ghi log. */
    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "[missing]";
        }
        String clean = email.trim();
        int at = clean.indexOf('@');
        if (at <= 0 || at >= clean.length() - 1) {
            return "***";
        }
        String local = clean.substring(0, at);
        String domain = clean.substring(at + 1);
        String maskedLocal = local.length() <= 2
                ? local.charAt(0) + "***"
                : local.charAt(0) + "***" + local.charAt(local.length() - 1);
        return maskedLocal + "@" + domain;
    }

    static DeliveryResult classifySendFailure(Throwable error) {
        Throwable cursor = error;
        for (int depth = 0; depth < 8 && cursor != null; depth++) {
            if (cursor instanceof AddressException || cursor instanceof UnsupportedEncodingException) {
                return DeliveryResult.permanent("INVALID_EMAIL", summarizeError(cursor));
            }
            if (cursor instanceof SendFailedException sfe) {
                boolean hasInvalid = sfe.getInvalidAddresses() != null && sfe.getInvalidAddresses().length > 0;
                boolean hasValidUnsent =
                        sfe.getValidUnsentAddresses() != null && sfe.getValidUnsentAddresses().length > 0;
                if (hasInvalid && !hasValidUnsent) {
                    return DeliveryResult.permanent("SMTP_INVALID_RECIPIENT", summarizeError(cursor));
                }
            }
            String msg = cursor.getMessage();
            if (msg != null && isPermanentSmtpMessage(msg)) {
                return DeliveryResult.permanent("SMTP_PERMANENT_REJECT", summarizeError(cursor));
            }
            if (cursor instanceof MessagingException me && me.getNextException() != null) {
                cursor = me.getNextException();
            } else {
                cursor = cursor.getCause();
            }
        }
        return DeliveryResult.transientFailure("SMTP_TRANSIENT_ERROR", summarizeError(error));
    }

    private static boolean isValidEmailAddress(String email) {
        if (email == null || !email.contains("@")) {
            return false;
        }
        try {
            InternetAddress parsed = new InternetAddress(email, true);
            parsed.validate();
            return parsed.getAddress() != null && parsed.getAddress().contains(".");
        } catch (AddressException e) {
            return false;
        }
    }

    private static boolean isPermanentSmtpMessage(String rawMessage) {
        String lower = rawMessage.toLowerCase(Locale.ROOT);
        return lower.contains("550 ")
                || lower.contains("551 ")
                || lower.contains("553 ")
                || lower.contains("5.1.1")
                || lower.contains("5.1.2")
                || lower.contains("5.1.10")
                || lower.contains("user unknown")
                || lower.contains("no such user")
                || lower.contains("mailbox unavailable")
                || lower.contains("recipient address rejected")
                || lower.contains("invalid address");
    }

    private static String summarizeError(Throwable error) {
        if (error == null) {
            return "Unknown error";
        }
        String msg = error.getMessage();
        String base = (msg == null || msg.isBlank()) ? error.getClass().getSimpleName() : msg;
        String clean = EmailTemplateRenderer.sanitizeHeader(base);
        return clean.length() > 450 ? clean.substring(0, 450) : clean;
    }
}
