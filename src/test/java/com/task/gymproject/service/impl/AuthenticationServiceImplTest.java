package com.task.gymproject.service.impl;

import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.service.api.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    @Test
    void authenticate_shouldCompleteSuccessfully_whenPasswordIsCorrect() {
        final var username = "john.doe";
        final var password = "password123";
        final var user = new UserEntity();
        user.setPassword(password);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);
        authenticationService.authenticate(username, password);

        verify(userService).getUserEntityByUserName(username);
    }

    @Test
    void authenticate_shouldThrowException_whenPasswordIsIncorrect() {
        final var username = "john.doe";
        final var password = "wrongPassword";
        final var user = new UserEntity();
        user.setPassword("password123");
        when(userService.getUserEntityByUserName(username)).thenReturn(user);

        final var exception = assertThrows(BadCredentialsException.class, () -> authenticationService.authenticate(username, password));
        assertEquals("Invalid username or password", exception.getMessage());
    }

    @Test
    void changeLogin_shouldChangePassword_whenOldPasswordIsCorrect() {
        final var username = "john.doe";
        final var oldPassword = "oldPassword123";
        final var newPassword = "newPassword123";
        final var user = new UserEntity();
        user.setPassword(oldPassword);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);
        authenticationService.changeLogin(username, oldPassword, newPassword);

        verify(userService).getUserEntityByUserName(username);
        verify(userService).changePassword(username, newPassword);
    }

    @Test
    void changeLogin_shouldThrowException_whenOldPasswordIsIncorrect() {
        final var username = "john.doe";
        final var oldPassword = "wrongPassword";
        final var newPassword = "newPassword123";
        final var user = new UserEntity();
        user.setPassword("oldPassword123");
        when(userService.getUserEntityByUserName(username)).thenReturn(user);

        final var exception = assertThrows(BadCredentialsException.class, () -> authenticationService.changeLogin(username, oldPassword, newPassword));
        assertEquals("Invalid username or password", exception.getMessage());
        verify(userService, never()).changePassword(username, newPassword);
    }
}