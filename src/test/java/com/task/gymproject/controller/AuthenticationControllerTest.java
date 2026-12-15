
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
        final var response = authenticationController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(authenticationService).authenticate("john.smith", "password");
    }

    @Test
    void shouldChangeLogin() {
        final var request = mock(ChangeLoginRequest.class);
        when(request.getUsername()).thenReturn("john.smith");
        when(request.getOldPassword()).thenReturn("oldPassword");
        when(request.getNewPassword()).thenReturn("newPassword");
        final var response = authenticationController.changeLogin(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(authenticationService).changeLogin("john.smith", "oldPassword", "newPassword");
    }
}
