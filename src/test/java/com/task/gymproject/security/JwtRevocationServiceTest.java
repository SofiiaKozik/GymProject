
package com.task.gymproject.security;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtRevocationServiceTest {

    private final JwtRevocationService jwtRevocationService = new JwtRevocationService();

    @Test
    void shouldRevokeToken() {
        final var token = "valid-token";
        final var expiration = Instant.now().plusSeconds(3600);

        jwtRevocationService.revokeToken(token, expiration);

        assertTrue(jwtRevocationService.isRevoked(token));
    }

    @Test
    void shouldReturnFalseWhenTokenIsNotRevoked() {
        final var token = "valid-token";

        assertFalse(jwtRevocationService.isRevoked(token));
    }

    @Test
    void shouldRemoveExpiredRevokedToken() {
        final var token = "expired-token";
        final var expiration = Instant.now().minusSeconds(3600);
        jwtRevocationService.revokeToken(token, expiration);

        assertFalse(jwtRevocationService.isRevoked(token));
        assertFalse(jwtRevocationService.isRevoked(token));
    }
}
