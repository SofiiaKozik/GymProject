package com.task.gymproject.security;

import com.task.gymproject.entity.Role;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.service.api.UserService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserService userService;

    @Mock
    private JwtRevocationService jwtRevocationService;

    @Mock
    private SecurityErrorResponseHandler securityErrorResponseHandler;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldContinueFilterChainWhenAuthorizationHeaderIsMissing() throws Exception {
        final var request = new MockHttpServletRequest();
        final var response = new MockHttpServletResponse();

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, userService, jwtRevocationService, securityErrorResponseHandler);
    }

    @Test
    void shouldContinueFilterChainWhenAuthorizationHeaderIsNotBearer() throws Exception {
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic token");
        final var response = new MockHttpServletResponse();

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, userService, jwtRevocationService, securityErrorResponseHandler);
    }

    @Test
    void shouldContinueFilterChainWhenAuthenticationAlreadyExists() throws Exception {
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        final var response = new MockHttpServletResponse();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("john.smith", null, List.of()));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, userService, jwtRevocationService, securityErrorResponseHandler);
    }

    @Test
    void shouldAuthenticateUserWithValidToken() throws Exception {
        final var username = "john.smith";
        final var token = "valid-token";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();
        final var user = new UserEntity();
        user.setIsActive(true);
        user.setRole(Role.TRAINER);
        when(jwtRevocationService.isRevoked(token)).thenReturn(false);
        when(jwtService.extractUsername(token)).thenReturn(username);
        when(jwtService.isTokenValid(token, username)).thenReturn(true);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);
        when(jwtService.extractRole(token)).thenReturn(Role.TRAINER);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(username, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        assertTrue(SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().contains(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_TRAINER")));
        verify(filterChain).doFilter(request, response);
        verify(jwtRevocationService).isRevoked(token);
        verify(jwtService).extractUsername(token);
        verify(jwtService).isTokenValid(token, username);
        verify(userService).getUserEntityByUserName(username);
        verify(jwtService).extractRole(token);
        verifyNoInteractions(securityErrorResponseHandler);
    }

    @Test
    void shouldRejectRevokedToken() throws Exception {
        final var token = "revoked-token";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();
        when(jwtRevocationService.isRevoked(token)).thenReturn(true);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(securityErrorResponseHandler).commence(eq(request), eq(response), any(BadCredentialsException.class));
        verify(filterChain, never()).doFilter(request, response);
        verifyNoInteractions(userService, jwtService);
    }

    @Test
    void shouldRejectInvalidToken() throws Exception {
        final var token = "invalid-token";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();
        when(jwtRevocationService.isRevoked(token)).thenReturn(false);
        when(jwtService.extractUsername(token)).thenReturn("john.smith");
        when(jwtService.isTokenValid(token, "john.smith")).thenReturn(false);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(securityErrorResponseHandler).commence(eq(request), eq(response), any(BadCredentialsException.class));
        verify(filterChain, never()).doFilter(request, response);
        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectInactiveUser() throws Exception {
        final var username = "john.smith";
        final var token = "valid-token";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();
        final var user = new UserEntity();
        user.setIsActive(false);
        user.setRole(Role.TRAINER);
        when(jwtRevocationService.isRevoked(token)).thenReturn(false);
        when(jwtService.extractUsername(token)).thenReturn(username);
        when(jwtService.isTokenValid(token, username)).thenReturn(true);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(securityErrorResponseHandler).commence(eq(request), eq(response), any(BadCredentialsException.class));
        verify(filterChain, never()).doFilter(request, response);
        verify(jwtService, never()).extractRole(token);
    }

    @Test
    void shouldRejectTokenWhenRoleDoesNotMatchUserRole() throws Exception {
        final var username = "john.smith";
        final var token = "valid-token";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();
        final var user = new UserEntity();
        user.setIsActive(true);
        user.setRole(Role.TRAINEE);
        when(jwtRevocationService.isRevoked(token)).thenReturn(false);
        when(jwtService.extractUsername(token)).thenReturn(username);
        when(jwtService.isTokenValid(token, username)).thenReturn(true);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);
        when(jwtService.extractRole(token)).thenReturn(Role.TRAINER);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(securityErrorResponseHandler).commence(eq(request), eq(response), any(BadCredentialsException.class));
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void shouldRejectTokenWhenUserDoesNotExist() throws Exception {
        final var username = "john.smith";
        final var token = "valid-token";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();
        when(jwtRevocationService.isRevoked(token)).thenReturn(false);
        when(jwtService.extractUsername(token)).thenReturn(username);
        when(jwtService.isTokenValid(token, username)).thenReturn(true);
        when(userService.getUserEntityByUserName(username))
                .thenThrow(new EntityNotFoundException("User not found"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(securityErrorResponseHandler).commence(eq(request), eq(response), any(BadCredentialsException.class));
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void shouldRejectTokenWhenJwtExceptionOccurs() throws Exception {
        final var token = "invalid-token";
        final var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        final var response = new MockHttpServletResponse();
        when(jwtRevocationService.isRevoked(token)).thenReturn(false);
        when(jwtService.extractUsername(token)).thenThrow(mock(JwtException.class));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(securityErrorResponseHandler).commence(eq(request), eq(response), any(BadCredentialsException.class));
        verify(filterChain, never()).doFilter(request, response);
    }
}