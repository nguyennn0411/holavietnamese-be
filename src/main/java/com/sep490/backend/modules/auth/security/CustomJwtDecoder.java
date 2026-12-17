package com.sep490.backend.modules.auth.security;

import com.nimbusds.jose.JOSEException;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sep490.backend.modules.auth.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.text.ParseException;
import java.util.Objects;

/**
 * Giải mã và kiểm tra JWT (chữ ký, hạn dùng, token đã bị đăng xuất).
 */
@Component
public class CustomJwtDecoder implements JwtDecoder {

    @Value("${jwt.secretKey}")
    private String signerKey;

    @Autowired
    @Lazy
    private AuthenticationService authenticationService;

    private NimbusJwtDecoder nimbusJwtDecoder = null;

    /** Giải mã token. */
    @Override
    public Jwt decode(String token) throws JwtException {
        try {
            authenticationService.verifyAccessToken(token);
        } catch (AppException e) {
            if (e.getErrorCode() == ErrorCode.JWT_EXPIRED) {
                throw new BadJwtException("JWT_EXPIRED");
            }
            throw new BadJwtException("JWT_INVALID");
        } catch (JOSEException | ParseException e) {
            throw new BadJwtException("JWT_INVALID");
        }

        if (Objects.isNull(nimbusJwtDecoder)) {
            SecretKeySpec secretKeySpec = new SecretKeySpec(signerKey.getBytes(), "HS256");
            nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(secretKeySpec)
                    .macAlgorithm(MacAlgorithm.HS256)
                    .build();
        }

        return nimbusJwtDecoder.decode(token);
    }
}
