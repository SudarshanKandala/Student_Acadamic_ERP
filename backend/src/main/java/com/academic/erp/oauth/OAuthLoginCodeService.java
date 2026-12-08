package com.academic.erp.oauth;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Exchanges one-time, short-lived OAuth callback codes for API bearer tokens. */
@Service
public class OAuthLoginCodeService {
    private static final long CODE_TTL_SECONDS = 120;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, LoginIdentity> pendingCodes = new ConcurrentHashMap<>();

    public String issue(LoginIdentity identity) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        pendingCodes.put(code, new LoginIdentity(
            identity.principalName(), identity.role(), identity.email(), identity.displayName(),
            Instant.now().plusSeconds(CODE_TTL_SECONDS)
        ));
        return code;
    }

    public Optional<LoginIdentity> consume(String code) {
        if (code == null || code.isBlank()) return Optional.empty();
        LoginIdentity identity = pendingCodes.remove(code);
        if (identity == null || !identity.expiresAt().isAfter(Instant.now())) return Optional.empty();
        return Optional.of(identity);
    }

    public record LoginIdentity(
        String principalName,
        String role,
        String email,
        String displayName,
        Instant expiresAt
    ) {
        public LoginIdentity(String principalName, String role, String email, String displayName) {
            this(principalName, role, email, displayName, Instant.now().plusSeconds(CODE_TTL_SECONDS));
        }
    }
}
