
package com.task.gymproject.security;

import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.service.api.UserService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtLogoutHandlerTest {

    @Mock
    private JwtRevocationService jwtRevocationService;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserService userService;

    @InjectMocks
    private JwtLogoutHandler jwtLogoutHandler;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnUnauthorizedWhenAuthorizationHeaderIsMissing() {
        final var request = new MockHttpServletRequest();
        final var response = new MockHttpServletResponse();

        jwtLogoutHandler.logout(request, response, null);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verifyNoInteractions(jwtService, userService, jwtRevocationService);
    }

    @Test
    void shouldReturnUnauthorizedWhenAuthorizationHeaderIsNotBearer() {
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic token");
        final var response = new MockHttpServletResponse();

        jwtLogoutHandler.logout(request, response, null);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verifyNoInteractions(jwtService, userService, jwtRevocationService);
    }

    @Test
    void shouldRevokeTokenWhenJwtIsValidAndUserIsActive() {
        final var token = "valid-token";
        final var username = "john.smith";
        final var expiration = new Date();
        final var user = new UserEntity();
        user.setIsActive(true);
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();

        when(jwtService.extractUsername(token)).thenReturn(username);
        when(jwtService.extractExpiration(token)).thenReturn(expiration.toInstant());
        when(jwtService.isTokenValid(token, username)).thenReturn(true);
        when(jwtRevocationService.isRevoked(token)).thenReturn(false);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);

        jwtLogoutHandler.logout(request, response, null);

        assertEquals(HttpServletResponse.SC_OK, response.getStatus());
        verify(jwtRevocationService).revokeToken(token, expiration.toInstant());
    }

    @Test
    void shouldReturnUnauthorizedWhenTokenIsInvalid() {
        final var token = "invalid-token";
        final var username = "john.smith";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();

        when(jwtService.extractUsername(token)).thenReturn(username);
        when(jwtService.extractExpiration(token)).thenReturn(new Date().toInstant());
        when(jwtService.isTokenValid(token, username)).thenReturn(false);

        jwtLogoutHandler.logout(request, response, null);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verify(jwtRevocationService, never()).revokeToken(token, new Date().toInstant());
        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnUnauthorizedWhenTokenIsAlreadyRevoked() {
        final var token = "revoked-token";
        final var username = "john.smith";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();

        when(jwtService.extractUsername(token)).thenReturn(username);
        when(jwtService.extractExpiration(token)).thenReturn(new Date().toInstant());
        when(jwtService.isTokenValid(token, username)).thenReturn(true);
        when(jwtRevocationService.isRevoked(token)).thenReturn(true);

        jwtLogoutHandler.logout(request, response, null);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verifyNoInteractions(userService);
        verify(jwtRevocationService, never()).revokeToken(token, new Date().toInstant());
    }

    @Test
    void shouldReturnUnauthorizedWhenUserIsInactive() {
        final var token = "valid-token";
        final var username = "john.smith";
        final var user = new UserEntity();
        user.setIsActive(false);
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();

        when(jwtService.extractUsername(token)).thenReturn(username);
        when(jwtService.extractExpiration(token)).thenReturn(new Date().toInstant());
        when(jwtService.isTokenValid(token, username)).thenReturn(true);
        when(jwtRevocationService.isRevoked(token)).thenReturn(false);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);

        jwtLogoutHandler.logout(request, response, null);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verify(jwtRevocationService, never()).revokeToken(token, new Date().toInstant());
    }

    @Test
    void shouldReturnUnauthorizedWhenUserDoesNotExist() {
        final var token = "valid-token";
        final var username = "john.smith";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();

        when(jwtService.extractUsername(token)).thenReturn(username);
        when(jwtService.extractExpiration(token)).thenReturn(new Date().toInstant());
        when(jwtService.isTokenValid(token, username)).thenReturn(true);
        when(jwtRevocationService.isRevoked(token)).thenReturn(false);
        when(userService.getUserEntityByUserName(username))
                .thenThrow(new EntityNotFoundException("User not found"));

        jwtLogoutHandler.logout(request, response, null);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verify(jwtRevocationService, never()).revokeToken(token, new Date().toInstant());
    }

    @Test
    void shouldReturnUnauthorizedWhenJwtServiceThrowsJwtException() {
        final var token = "invalid-token";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();

        when(jwtService.extractUsername(token)).thenThrow(new JwtException("Invalid token"));

        jwtLogoutHandler.logout(request, response, null);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        verifyNoInteractions(userService, jwtRevocationService);
    }

    @Test
    void shouldClearSecurityContextAfterLogout() {
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");
        final var response = new MockHttpServletResponse();
        final var authentication = new UsernamePasswordAuthenticationToken(
                "john.smith", null
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        jwtLogoutHandler.logout(request, response, authentication);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
