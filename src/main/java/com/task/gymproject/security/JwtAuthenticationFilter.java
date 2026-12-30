
package com.task.gymproject.security;

import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.service.api.UserService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserService userService;
    private final JwtRevocationService jwtRevocationService;
    private final SecurityErrorResponseHandler securityErrorResponseHandler;

    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final @NonNull HttpServletResponse response,
                                    final @NonNull FilterChain filterChain) throws ServletException, IOException {

        final var authorizationHeader = request.getHeader("Authorization");
        if (!isBearerToken(authorizationHeader)) {
            filterChain.doFilter(request, response);
            return;
        }
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }
        final var token = authorizationHeader.substring(7);

        try {
            final var username = validateToken(token);
            final var user = userService.getUserEntityByUserName(username);
            validateUser(user);
            validateTokenRole(token, user);
            setAuthentication(request, username, user.getRole().name());

        } catch (JwtException | IllegalArgumentException | EntityNotFoundException | BadCredentialsException exception) {
            SecurityContextHolder.clearContext();
            securityErrorResponseHandler.commence(request, response, new BadCredentialsException("Invalid JWT"));

            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isBearerToken(final String authorizationHeader) {
        return authorizationHeader != null && authorizationHeader.startsWith("Bearer ");
    }

    private String validateToken(final String token) {
        if (jwtRevocationService.isRevoked(token)) {
            throw new BadCredentialsException("Invalid JWT");
        }
        final var username = jwtService.extractUsername(token);
        if (!jwtService.isTokenValid(token, username)) {
            throw new BadCredentialsException("Invalid JWT");
        }

        return username;
    }

    private void validateUser(final UserEntity user) {
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BadCredentialsException("Invalid JWT");
        }
    }

    private void validateTokenRole(final String token, final UserEntity user) {
        final var tokenRole = jwtService.extractRole(token);

        if (tokenRole != user.getRole()) {
            throw new BadCredentialsException("Invalid JWT");
        }
    }

    private void setAuthentication(final HttpServletRequest request,
                                   final String username,
                                   final String role) {
        final var authentication = new UsernamePasswordAuthenticationToken(username, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));

        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
