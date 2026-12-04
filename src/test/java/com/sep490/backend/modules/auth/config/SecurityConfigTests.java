
package com.sep490.backend.modules.auth.config;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConfigTests {

    @Test
    void backendSecurityKeepsAdminAndContentNamespacesExclusive()
            throws Exception {

        Path path = Path.of(
                "src/main/java/com/sep490/backend/modules/auth/config/SecurityConfig.java"
        );

        String security = Files.readString(path);

        assertThat(security)
                .contains(
                        "requestMatchers(\"/api/content/**\").hasRole(\"CONTENT_CREATOR\")"
                )
                .contains(
                        "requestMatchers(\"/api/admin/**\").hasRole(\"ADMIN\")"
                )
                .doesNotContain(
                        "requestMatchers(\"/api/admin/**\").hasAnyRole(\"ADMIN\", \"CONTENT_CREATOR\")"
                );
    }
}
