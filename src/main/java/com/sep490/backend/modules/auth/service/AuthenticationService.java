package com.sep490.backend.modules.auth.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sep490.backend.modules.auth.dto.request.AuthenticationRequest;
import com.sep490.backend.modules.auth.dto.request.GoogleLoginRequest;
import com.sep490.backend.modules.auth.dto.request.IntrospectRequest;
import com.sep490.backend.modules.auth.dto.request.LogoutRequest;
import com.sep490.backend.modules.auth.dto.request.RefreshRequest;
import com.sep490.backend.modules.auth.dto.request.ResetPasswordRequest;
import com.sep490.backend.modules.auth.dto.response.AuthenticationResponse;
import com.sep490.backend.modules.auth.dto.response.IntrospectResponse;
import com.sep490.backend.modules.auth.entity.Role;
import com.sep490.backend.modules.auth.entity.User;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.common.notification.NotificationEventCode;
import com.sep490.backend.common.notification.NotificationMessage;
import com.sep490.backend.common.notification.NotificationPort;
import com.sep490.backend.common.notification.NotificationType;
import com.sep490.backend.modules.auth.repository.RoleRepository;
import com.sep490.backend.modules.auth.repository.UserRepository;
import com.sep490.backend.common.maintenance.SystemMaintenanceService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Nghiệp vụ xác thực: đăng nhập (mật khẩu, Google), xác minh email bằng OTP, quên mật khẩu,
 * tạo/làm mới/vô hiệu JWT.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final long REGISTRATION_OTP_EXPIRY_MINUTES = 10;
    private static final long PASSWORD_RESET_OTP_EXPIRY_MINUTES = 15;

    UserRepository userRepository;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;
    EmailService emailService;
    NotificationPort notifications;
    SystemMaintenanceService maintenance;
    @NonFinal
    @Autowired(required = false)
    PasswordPolicyValidator passwordPolicyValidator = new PasswordPolicyValidator();
    @NonFinal
    @Autowired(required = false)
    NotificationStreamHub notificationStreamHub;

    Set<String> invalidatedTokens = Collections.newSetFromMap(new ConcurrentHashMap<>());
    Map<String, Instant> userRoleChangedAt = new ConcurrentHashMap<>();

    /** Vô hiệu mọi phiên của một người dùng (khi đổi mật khẩu, khóa tài khoản). */
    public void invalidateUserSessions(String username) {
        if (username != null && !username.isBlank()) {
            userRoleChangedAt.put(username.trim().toLowerCase(Locale.ROOT), Instant.now());
        }
    }

    @NonFinal
    @Value("${jwt.secretKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.expiration}")
    protected long VALID_DURATION;

    @NonFinal
    @Value("${jwt.refresh-duration}")
    protected long REFRESHABLE_DURATION;

    @NonFinal
    @Value("${google.client-id:}")
    protected String GOOGLE_CLIENT_ID;

    @NonFinal
    @Value("${app.frontend-origin:http://localhost:5173}")
    String frontendOrigin = "http://localhost:5173";

    @NonFinal
    @Value("${app.frontend-url:}")
    String appFrontendUrl = "";

    @NonFinal
    @Value("${server.servlet.session.cookie.secure:false}")
    boolean sessionCookieSecure = false;

    @NonFinal
    @Value("${app.auth.dev-otp-response-enabled:true}")
    boolean devOtpResponseEnabled = true;

    @NonFinal
    @Autowired(required = false)
    Environment springEnvironment;

    /** Đăng nhập bằng mật khẩu. */
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        String identifier = request.getUsername() != null ? request.getUsername().trim() : "";
        var user = userRepository
                .findActiveByUsernameWithRoles(identifier)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());
        if (!authenticated) throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        if (!user.isEnabled() || !"ACTIVE".equals(user.getStatus())) throw new AppException(ErrorCode.USER_DEACTIVATED);
        if (!Boolean.TRUE.equals(user.getEmailVerified()) && user.getEmailVerificationToken() != null) {
            throw new AppException(ErrorCode.EMAIL_NOT_VERIFIED);
        }
        maintenance.requireAllowedRole(user.getRole());

        String token = generateToken(user);
        log.info("User [{}] đã đăng nhập thành công", request.getUsername());

        String singleRole = normalizeSingleRole(user);

        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .role(singleRole)
                .permissions(extractPermissions(user))
                .build();
    }

    /** Đăng nhập bằng Google (tạo tài khoản nếu chưa có). */
    @Transactional
    public AuthenticationResponse authenticateGoogle(GoogleLoginRequest request) {
        if (GOOGLE_CLIENT_ID == null || GOOGLE_CLIENT_ID.isBlank() || GOOGLE_CLIENT_ID.contains("your-google-client-id")) {
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN);
        }
        GoogleIdTokenVerifier.Builder verifierBuilder = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(), GsonFactory.getDefaultInstance());

        if (GOOGLE_CLIENT_ID != null && !GOOGLE_CLIENT_ID.isBlank() && !GOOGLE_CLIENT_ID.contains("your-google-client-id")) {
            verifierBuilder.setAudience(Collections.singletonList(GOOGLE_CLIENT_ID));
        }

        GoogleIdTokenVerifier verifier = verifierBuilder.build();
        GoogleIdToken idToken;
        try {
            idToken = verifier.verify(request.getCredential());
        } catch (Exception e) {
            log.error("Lỗi khi verify Google ID token: {}", e.getMessage());
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN);
        }

        if (idToken == null) {
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN);
        }

        GoogleIdToken.Payload payload = idToken.getPayload();
        String email = payload.getEmail();
        if (email == null || email.isBlank()) {
            throw new AppException(ErrorCode.INVALID_GOOGLE_TOKEN);
        }

        String fullName = (String) payload.get("name");
        String pictureUrl = (String) payload.get("picture");

        Optional<User> existingUser = userRepository.findActiveByEmailWithRoles(email);
        if (maintenance.isEnabled() && existingUser.isEmpty()) {
            throw new AppException(ErrorCode.SYSTEM_MAINTENANCE);
        }
        boolean newAccount = existingUser.isEmpty();
        User user = existingUser.orElseGet(() -> {
            Role learnerRole = roleRepository.findByName("LEARNER")
                    .orElseGet(() -> {
                        Role role = new Role();
                        role.setName("LEARNER");
                        role.setDescription("Học viên học tiếng Việt");
                        return roleRepository.save(role);
                    });

            User newUser = new User();
            newUser.setUsername(email);
            newUser.setEmail(email);
            newUser.setFullName(fullName != null && !fullName.isBlank() ? fullName : email);
            newUser.setAvatarUrl(pictureUrl);
            newUser.setNativeLanguage("en");
            newUser.setTargetLevel(null);
            newUser.setEmailVerified(true);
            newUser.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
            newUser.setStatus("ACTIVE");
            newUser.setEnabled(true);
            newUser.setRole("LEARNER");
            return userRepository.save(newUser);
        });

        if (newAccount) {
            notifications.send(user.getId(), NotificationMessage.standard(
                    "Chào mừng đến với Hola Vietnamese!",
                    "Hồ sơ học tiếng Việt của bạn đã sẵn sàng. Hãy chọn mục tiêu và bắt đầu bài học đầu tiên.",
                    NotificationType.WELCOME,
                    "/onboarding").withEnglish(
                    "Welcome to Hola Vietnamese!",
                    "Your Vietnamese learning profile is ready. Choose your goals and start your first lesson.")
                    .withEvent(NotificationEventCode.WELCOME_ACCOUNT));
        }

        if (!user.isEnabled() || !"ACTIVE".equals(user.getStatus())) {
            throw new AppException(ErrorCode.USER_DEACTIVATED);
        }
        maintenance.requireAllowedRole(user.getRole());

        String token = generateToken(user);
        log.info("Học viên đăng nhập Google thành công: [{}]", email);

        String singleRole = normalizeSingleRole(user);

        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .role(singleRole)
                .permissions(extractPermissions(user))
                .build();
    }

    /** Xác minh email bằng liên kết. */
    @Transactional
    public void verifyEmail(String token) {
        if (token == null || token.matches("\\d{6}")) {
            throw new AppException(ErrorCode.INVALID_OTP);
        }
        User user = userRepository.findByEmailVerificationToken(token)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_OTP));

        completeEmailVerification(user);
    }

    /** Xác minh email bằng OTP. */
    @Transactional
    public void verifyRegistrationOtp(String email, String otp) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_OTP));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            return;
        }
        if (otp == null || !otp.equals(user.getEmailVerificationToken())) {
            throw new AppException(ErrorCode.INVALID_OTP);
        }

        completeEmailVerification(user);
    }

    /** Tạo và gửi mã OTP xác minh đăng ký. */
    @Transactional
    public String sendRegistrationVerificationOtp(User user) {
        String otp = generateOtp();
        user.setEmailVerificationToken(otp);
        user.setVerificationTokenExpiry(LocalDateTime.now().plusMinutes(REGISTRATION_OTP_EXPIRY_MINUTES));
        userRepository.save(user);

        if (emailService.sendRegistrationVerificationOtp(
                user.getEmail(), otp, REGISTRATION_OTP_EXPIRY_MINUTES)) {
            log.info("Registration verification OTP sent to [{}]", user.getEmail());
            return null;
        }
        if (emailService.isConfigured()) {
            throw new AppException(ErrorCode.MAIL_DELIVERY_FAILED);
        }
        if (shouldExposeDevelopmentOtp()) {
            log.warn("Mail is disabled; returning registration OTP in the development response for [{}]", user.getEmail());
            return otp;
        }
        return null;
    }

    private void completeEmailVerification(User user) {

        if (user.getVerificationTokenExpiry() == null
                || !user.getVerificationTokenExpiry().isAfter(LocalDateTime.now())) {
            throw new AppException(ErrorCode.INVALID_OTP);
        }

        user.setEmailVerified(true);
        user.setEmailVerificationToken(null);
        user.setVerificationTokenExpiry(null);
        userRepository.save(user);
        notifications.send(user.getId(), NotificationMessage.standard(
                "Xác minh email thành công",
                "Chào mừng bạn đến với Hola Vietnamese. Hãy hoàn thiện mục tiêu học tập để bắt đầu.",
                NotificationType.WELCOME,
                "/onboarding").withEnglish(
                "Email verified",
                "Welcome to Hola Vietnamese. Set your learning goals to get started.")
                .withEvent(NotificationEventCode.WELCOME_ACCOUNT));
    }

    /** Gửi lại mã xác minh. */
    @Transactional
    public String resendVerificationEmail(String email) {
        User user = userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            return null;
        }

        String otp = generateOtp();
        user.setEmailVerificationToken(otp);
        user.setVerificationTokenExpiry(LocalDateTime.now().plusMinutes(REGISTRATION_OTP_EXPIRY_MINUTES));
        userRepository.save(user);

        boolean sent = emailService.sendRegistrationVerificationOtp(
                user.getEmail(), otp, REGISTRATION_OTP_EXPIRY_MINUTES);
        if (!sent && emailService.isConfigured()) {
            throw new AppException(ErrorCode.MAIL_DELIVERY_FAILED);
        }
        log.info("Registration verification OTP regenerated for [{}]", user.getEmail());
        return !sent && shouldExposeDevelopmentOtp() ? otp : null;
    }

    private String generateOtp() {
        return String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    /** Quên mật khẩu: tạo và gửi OTP. */
    @Transactional
    public String initiateForgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        String otp = generateOtp();
        user.setResetPasswordOtp(otp);
        user.setResetPasswordOtpExpiry(LocalDateTime.now().plusMinutes(PASSWORD_RESET_OTP_EXPIRY_MINUTES));
        userRepository.save(user);

        boolean sent = emailService.sendPasswordResetOtp(
                user.getEmail(), otp, PASSWORD_RESET_OTP_EXPIRY_MINUTES);
        if (sent) {
            log.info("Đã gửi mã OTP khôi phục mật khẩu cho email [{}]", email);
            return null;
        }
        if (emailService.isConfigured()) {
            throw new AppException(ErrorCode.MAIL_DELIVERY_FAILED);
        }
        if (shouldExposeDevelopmentOtp()) {
            log.warn("Mail is disabled; returning password reset OTP in the development response for [{}]", email);
            return otp;
        }
        return null;
    }

    private boolean shouldExposeDevelopmentOtp() {
        if (emailService.isConfigured() || !devOtpResponseEnabled) {
            return false;
        }
        if (EmailLinkResolver.isProductionRuntime(springEnvironment, sessionCookieSecure)) {
            return false;
        }
        return new EmailLinkResolver(
                frontendOrigin,
                appFrontendUrl,
                sessionCookieSecure,
                new EmailProperties(),
                springEnvironment)
                .isLocalDevelopmentOrigin();
    }

    /** Kiểm tra OTP quên mật khẩu. */
    @Transactional
    public boolean verifyForgotPasswordOtp(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (user.getResetPasswordOtp() == null || !user.getResetPasswordOtp().equals(otp)) {
            return false;
        }
        return user.getResetPasswordOtpExpiry() != null && user.getResetPasswordOtpExpiry().isAfter(LocalDateTime.now());
    }

    /** Đặt lại mật khẩu bằng OTP. */
    @Transactional
    public void resetPasswordWithOtp(ResetPasswordRequest request) {
        if (!verifyForgotPasswordOtp(request.getEmail(), request.getOtp())) {
            throw new AppException(ErrorCode.INVALID_OTP);
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        passwordPolicyValidator.validate(request.getNewPassword(), user.getUsername(), user.getEmail());

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setResetPasswordOtp(null);
        user.setResetPasswordOtpExpiry(null);
        userRepository.save(user);
        notifications.send(user.getId(), NotificationMessage.mandatory(
                "Mật khẩu đã được đặt lại",
                "Mật khẩu tài khoản của bạn vừa được đặt lại. Nếu không phải bạn thực hiện, hãy liên hệ hỗ trợ ngay.",
                NotificationType.SECURITY,
                "/settings").withEnglish(
                "Password reset",
                "Your account password was just reset. If this was not you, contact support immediately.")
                .withEvent(NotificationEventCode.SECURITY_PASSWORD_RESET));
    }

    /** Kiểm tra token. */
    public IntrospectResponse introspect(IntrospectRequest request) throws JOSEException, ParseException {
        boolean isValid = true;
        try {
            verifyToken(cleanToken(request.getToken()), false);
        } catch (Exception e) {
            isValid = false;
        }
        return IntrospectResponse.builder().valid(isValid).build();
    }

    /** Kiểm tra token truy cập, phân biệt hết hạn và không hợp lệ. */
    public void verifyAccessToken(String token) throws JOSEException, ParseException {
        verifyToken(cleanToken(token), false);
    }

    /** Làm mới token. */
    public AuthenticationResponse refreshToken(RefreshRequest request) {
        String rawToken = cleanToken(request.getToken());
        final SignedJWT signedJWT;
        try {
            signedJWT = verifyToken(rawToken, true);
        } catch (AppException e) {
            throw e;
        } catch (ParseException | JOSEException e) {
            log.warn("Không thể giải mã token khi làm mới: {}", e.getMessage());
            throw new AppException(ErrorCode.TOKEN_REFRESH_FAILED);
        }

        try {
            var jit = signedJWT.getJWTClaimsSet().getJWTID();
            var username = signedJWT.getJWTClaimsSet().getSubject();
            var user = userRepository.findActiveByUsernameWithRoles(username)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

            // Check before invalidating the existing token so a learner session is preserved.
            maintenance.requireAllowedRole(user.getRole());

            invalidatedTokens.add(jit);
            var token = generateToken(user);
            log.info("Làm mới token thành công cho user [{}]", username);

            String singleRole = normalizeSingleRole(user);

            return AuthenticationResponse.builder()
                    .token(token)
                    .authenticated(true)
                    .userId(user.getId())
                    .username(user.getUsername())
                    .fullName(user.getFullName())
                    .role(singleRole)
                    .permissions(extractPermissions(user))
                    .build();
        } catch (ParseException e) {
            log.warn("Lỗi đọc claims khi làm mới token: {}", e.getMessage());
            throw new AppException(ErrorCode.TOKEN_REFRESH_FAILED);
        }
    }

    /** Đăng xuất: đưa token vào danh sách vô hiệu. */
    public void logout(String token) {
        if (token == null || token.isBlank()) {
            log.info("Logout được gọi mà không có token hợp lệ - bỏ qua");
            return;
        }
        try {
            String rawToken = cleanToken(token);
            var signToken = verifyToken(rawToken, true);
            String jit = signToken.getJWTClaimsSet().getJWTID();
            invalidatedTokens.add(jit);
            log.info("Token [{}] đã được đưa vào blacklist thành công", jit);
            closeNotificationStreams(signToken.getJWTClaimsSet().getSubject());
        } catch (Exception e) {
            log.info("Token đã hết hạn hoặc không hợp lệ khi logout - bỏ qua");
        }
    }

    /** An SSE stream outlives the request that opened it, so logout must end it explicitly. */
    private void closeNotificationStreams(String subject) {
        if (notificationStreamHub == null || subject == null || subject.isBlank()) {
            return;
        }
        userRepository.findActiveByUsernameWithRoles(subject)
                .map(User::getId)
                .ifPresent(notificationStreamHub::disconnect);
    }

    public void logout(LogoutRequest request) {
        if (request != null) {
            logout(request.getToken());
        }
    }

    /** Bỏ tiền tố Bearer khỏi token. */
    public String cleanToken(String token) {
        if (token == null) return null;
        token = token.trim();
        if (token.startsWith("Bearer ")) {
            return token.substring(7).trim();
        }
        return token;
    }

    /** Tạo JWT cho người dùng. */
    public String generateToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername() == null ? user.getEmail() : user.getUsername())
                .issuer("holavietnamese.com")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(VALID_DURATION, ChronoUnit.MILLIS).toEpochMilli()))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .claim("userId", user.getId())
                .claim("fullName", user.getFullName())
                .claim("role", normalizeSingleRole(user))
                .claim("iat_ms", System.currentTimeMillis())
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Không thể tạo token JWT", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    private SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException {
        if (token == null || token.isBlank()) {
            throw new AppException(ErrorCode.JWT_INVALID);
        }

        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);

        Date issueTime = signedJWT.getJWTClaimsSet().getIssueTime();
        Date expiryTime = isRefresh
                ? (issueTime == null ? null : new Date(issueTime
                        .toInstant()
                        .plus(REFRESHABLE_DURATION, ChronoUnit.MILLIS)
                        .toEpochMilli()))
                : signedJWT.getJWTClaimsSet().getExpirationTime();

        boolean verified = signedJWT.verify(verifier);
        if (!verified) {
            throw new AppException(ErrorCode.JWT_INVALID);
        }
        if (expiryTime == null || expiryTime.before(new Date())) {
            throw new AppException(isRefresh ? ErrorCode.REFRESH_TOKEN_EXPIRED : ErrorCode.JWT_EXPIRED);
        }

        String jit = signedJWT.getJWTClaimsSet().getJWTID();
        if (jit != null && invalidatedTokens.contains(jit)) {
            throw new AppException(ErrorCode.JWT_INVALID);
        }

        String subject = signedJWT.getJWTClaimsSet().getSubject();
        if (subject != null && issueTime != null) {
            Instant changedAt = userRoleChangedAt.get(subject.trim().toLowerCase(Locale.ROOT));
            if (changedAt != null) {
                Object iatMsClaim = signedJWT.getJWTClaimsSet().getClaim("iat_ms");
                long tokenIatMs = iatMsClaim instanceof Number num ? num.longValue() : issueTime.getTime();
                if (tokenIatMs < changedAt.toEpochMilli()) {
                    throw new AppException(ErrorCode.JWT_INVALID);
                }
            }
        }

        return signedJWT;
    }

    private String normalizeSingleRole(User user) {
        return com.sep490.backend.modules.auth.entity.AccountRole.normalizeStored(user.getRole());
    }

    private String[] buildScope(User user) {
        Set<String> scopes = new LinkedHashSet<>();
        String singleRole = normalizeSingleRole(user);
        scopes.add("ROLE_" + singleRole);
        scopes.addAll(extractPermissions(user));
        return scopes.toArray(new String[0]);
    }

    private Set<String> extractPermissions(User user) {
        return roleRepository.findByName(normalizeSingleRole(user))
                .map(role -> role.getPermissions() == null ? Set.<String>of() : Set.copyOf(role.getPermissions()))
                .orElseGet(Set::of);
    }
}
