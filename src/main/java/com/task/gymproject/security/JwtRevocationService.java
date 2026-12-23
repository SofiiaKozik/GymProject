package com.task.gymproject.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class JwtRevocationService {

    private final ConcurrentHashMap<String, Instant> revokedTokens = new ConcurrentHashMap<>();

    public void revokeToken(final String token, final Instant expiration) {
        revokedTokens.put(token, expiration);
    }

    public boolean isRevoked(final String token) {
        final var expiration = revokedTokens.get(token);
        if (expiration == null) {
            return false;
        }
        if (expiration.isBefore(Instant.now())) {
            revokedTokens.remove(token);
            return false;
        }

        return true;
    }
}