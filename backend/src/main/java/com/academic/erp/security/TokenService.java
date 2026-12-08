package com.academic.erp.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory bearer-token store for the local single-instance teaching/demo deployment. */
@Service
public class TokenService {
    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, TokenSession> sessions = new ConcurrentHashMap<>();
    private final long ttlHours;

    public TokenService(@Value("${app.security.token-ttl-hours:8}") long ttlHours) {
        this.ttlHours = Math.max(1, ttlHours);
    }

    public TokenSession create(String principalName, String role, String email, String displayName) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expiresAt = Instant.now().plus(ttlHours, ChronoUnit.HOURS);
        TokenSession session = new TokenSession(token, principalName, role, email, displayName, expiresAt);
        sessions.put(token, session);
        return session;
    }

    public Optional<TokenSession> findSession(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        TokenSession session = sessions.get(token);
        if (session == null) return Optional.empty();
        if (!session.expiresAt().isAfter(Instant.now())) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(session);
    }

    public void revoke(String token) {
        if (token != null) sessions.remove(token);
    }

    public record TokenSession(
        String token,
        String principalName,
        String role,
        String email,
        String displayName,
        Instant expiresAt
    ) { }
}
