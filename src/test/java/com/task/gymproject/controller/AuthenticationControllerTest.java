
package com.task.gymproject.controller;

import com.task.gymproject.controller.v1.AuthenticationController;
import com.task.gymproject.request.ChangeLoginRequest;
import com.task.gymproject.request.LoginRequest;
import com.task.gymproject.service.api.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private AuthenticationController authenticationController;

    @Test
    void shouldLogin() {
        final var request = mock(LoginRequest.class);
        when(request.getUsername()).thenReturn("john.smith");
        when(request.getPassword()).thenReturn("password");
        when(authenticationService.authenticate("john.smith", "password")).thenReturn("jwt-token");

        final var response = authenticationController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("jwt-token", response.getBody().getToken());
        assertEquals("Bearer", response.getBody().getTokenType());
        verify(authenticationService).authenticate("john.smith", "password");
    }

    @Test
    void shouldChangeLogin() {
        final var request = mock(ChangeLoginRequest.class);
        when(request.getOldPassword()).thenReturn("oldPassword");
        when(request.getNewPassword()).thenReturn("newPassword");
        final var response = authenticationController.changeLogin("john.smith", request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(authenticationService).changeLogin("john.smith", "oldPassword", "newPassword");
    }

    @Test
    void shouldPropagateAuthenticationFailure() {
        final var request = new LoginRequest("john.smith", "wrongPassword");
        when(authenticationService.authenticate("john.smith", "wrongPassword"))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class, () -> authenticationController.login(request));
        verify(authenticationService).authenticate("john.smith", "wrongPassword");
    }

    @Test
    void shouldPropagatePasswordChangeFailure() {
        final var request = new ChangeLoginRequest("ignored.username", "oldPassword", "newPassword");
        doThrow(new BadCredentialsException("Invalid current password"))
                .when(authenticationService)
                .changeLogin("john.smith", "oldPassword", "newPassword");

        assertThrows(BadCredentialsException.class,
                () -> authenticationController.changeLogin("john.smith", request));
        verify(authenticationService).changeLogin("john.smith", "oldPassword", "newPassword");
    }
}
