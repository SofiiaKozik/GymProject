package com.task.gymproject.security;

import com.task.gymproject.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final long EXPIRATION_MS = 3600000L;

    private JwtService jwtService;
    private SecretKey signingKey;

    @BeforeEach
    void setUp() {
        final var secret = Base64.getEncoder().encodeToString(
                "012345678901234567890123456789012345678901234567".getBytes()
        );
        jwtService = new JwtService(secret, EXPIRATION_MS);
        signingKey = io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                Base64.getDecoder().decode(secret)
        );
    }

    @Test
    void shouldGenerateToken() {
        final var username = "john.smith";

        final var token = jwtService.generateToken(username, Role.TRAINER);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertTrue(jwtService.isTokenValid(token, username));
    }

    @Test
    void shouldExtractUsername() {
        final var username = "john.smith";
        final var token = jwtService.generateToken(username, Role.TRAINER);

        final var result = jwtService.extractUsername(token);

        assertEquals(username, result);
    }

    @Test
    void shouldReturnTrueWhenTokenIsValid() {
        final var username = "john.smith";
        final var token = jwtService.generateToken(username, Role.TRAINER);

        assertTrue(jwtService.isTokenValid(token, username));
    }

    @Test
    void shouldReturnFalseWhenUsernameDoesNotMatch() {
        final var token = jwtService.generateToken("john.smith", Role.TRAINER);

        assertFalse(jwtService.isTokenValid(token, "jane.smith"));
    }

    @Test
    void shouldReturnFalseWhenTokenIsInvalid() {
        final var token = "invalid-token";

        assertFalse(jwtService.isTokenValid(token, "john.smith"));
    }

    @Test
    void shouldExtractExpiration() {
        final var token = jwtService.generateToken("john.smith", Role.TRAINER);

        final var expiration = jwtService.extractExpiration(token);

        assertTrue(expiration.isAfter(Instant.now()));
        assertTrue(expiration.isBefore(Instant.now().plusMillis(EXPIRATION_MS + 1000)));
    }

    @Test
    void shouldExtractRole() {
        final var token = jwtService.generateToken("john.smith", Role.TRAINER);

        final var role = jwtService.extractRole(token);

        assertEquals(Role.TRAINER, role);
    }

    @Test
    void shouldThrowExceptionWhenExtractingUsernameFromInvalidToken() {
        final var token = "invalid-token";

        org.junit.jupiter.api.Assertions.assertThrows(
                io.jsonwebtoken.JwtException.class,
                () -> jwtService.extractUsername(token)
        );
    }
}
