package ir.omid.wallet.common.util;

import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

public class AuthUtil {
    public static RequestPostProcessor auth(String subject) {
        return auth(subject, UUID.randomUUID().toString());
    }
    public static RequestPostProcessor auth(String subject, String jti) {
        return jwt().jwt(j -> j
                .subject(subject)
                .jti(jti)
                .issuedAt(Instant.now().minusSeconds(60))
                .expiresAt(Instant.now().plusSeconds(3600))
        );
    }

}
