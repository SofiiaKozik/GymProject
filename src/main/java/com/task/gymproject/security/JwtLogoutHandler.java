package com.task.gymproject.security;

import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.service.api.UserService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtLogoutHandler implements LogoutHandler {

    private final JwtRevocationService jwtRevocationService;
    private final JwtService jwtService;
    private final UserService userService;

    @Override
    public void logout(final HttpServletRequest request,
                       final HttpServletResponse response,
                       final Authentication authentication) {

        final var authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        final var token = authorizationHeader.substring(7);

        try {
            final var username = jwtService.extractUsername(token);
            final var expiration = jwtService.extractExpiration(token);
            if (!jwtService.isTokenValid(token, username) || jwtRevocationService.isRevoked(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            final var user = userService.getUserEntityByUserName(username);
            if (!user.getIsActive()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            jwtRevocationService.revokeToken(token, expiration);
            response.setStatus(HttpServletResponse.SC_OK);

        } catch (JwtException | IllegalArgumentException | EntityNotFoundException exception) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}