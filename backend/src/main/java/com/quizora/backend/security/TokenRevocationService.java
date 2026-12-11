package com.quizora.backend.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory deny-list of revoked JWTs (populated by POST /api/auth/logout).
 * Entries expire with the token itself, so the map stays small.
 * Note: this is per-instance memory — swap for Redis/DB if the API is scaled out.
 */
@Service
public class TokenRevocationService {

    private final Map<String, Instant> revokedTokens = new ConcurrentHashMap<>();

    public void revoke(String token, Instant expiresAt) {
        if (token == null || token.isBlank() || expiresAt == null) {
            return;
        }
        revokedTokens.put(token, expiresAt);
        purgeExpired();
    }

    public boolean isRevoked(String token) {
        if (token == null) {
            return false;
        }
        Instant expiresAt = revokedTokens.get(token);
        if (expiresAt == null) {
            return false;
        }
        if (Instant.now().isAfter(expiresAt)) {
            revokedTokens.remove(token);
            return false;
        }
        return true;
    }

    private void purgeExpired() {
        Instant now = Instant.now();
        revokedTokens.entrySet().removeIf(entry -> now.isAfter(entry.getValue()));
    }
}
