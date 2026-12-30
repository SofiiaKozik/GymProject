package com.task.gymproject.service.impl;

import com.task.gymproject.entity.Role;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.security.JwtService;
import com.task.gymproject.service.api.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    @Test
    void authenticate_shouldCompleteSuccessfully_whenPasswordIsCorrect() {
        final var username = "john.doe";
        final var password = "password123";
        final var token = "jwt-token";
        final var user = new UserEntity();
        user.setPassword("encodedPassword");
        user.setIsActive(true);
        user.setRole(Role.TRAINEE);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);
        when(passwordEncoder.matches(password, user.getPassword())).thenReturn(true);
        when(jwtService.generateToken(username, user.getRole())).thenReturn(token);

        final var result = authenticationService.authenticate(username, password);

        assertEquals(token, result);
        verify(userService).getUserEntityByUserName(username);
        verify(passwordEncoder).matches(password, user.getPassword());
        verify(jwtService).generateToken(username, user.getRole());
    }

    @Test
    void authenticate_shouldThrowException_whenPasswordIsIncorrect() {
        final var username = "john.doe";
        final var password = "wrongPassword";
        final var user = new UserEntity();
        user.setPassword("encodedPassword");
        user.setIsActive(true);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);
        when(passwordEncoder.matches(password, user.getPassword())).thenReturn(false);

        final var exception = assertThrows(BadCredentialsException.class, () -> authenticationService.authenticate(username, password));

        assertEquals("Invalid username or password", exception.getMessage());
        verify(userService).registerFailedLoginAttempt(username);
        verify(jwtService, never()).generateToken(username, user.getRole());
    }

    @Test
    void authenticate_shouldThrowException_whenUserIsInactive() {
        final var username = "john.doe";
        final var password = "password123";
        final var user = new UserEntity();
        user.setPassword("encodedPassword");
        user.setIsActive(false);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);

        final var exception = assertThrows(BadCredentialsException.class, () -> authenticationService.authenticate(username, password));

        assertEquals("Invalid username or password", exception.getMessage());
        verify(passwordEncoder, never()).matches(password, user.getPassword());
        verify(jwtService, never()).generateToken(username, user.getRole());
    }

    @Test
    void authenticate_shouldThrowException_whenUserIsLocked() {
        final var username = "john.doe";
        final var password = "password123";
        final var user = new UserEntity();
        user.setPassword("encodedPassword");
        user.setIsActive(true);
        user.setLockedUntil(Instant.now().plusSeconds(300));
        when(userService.getUserEntityByUserName(username)).thenReturn(user);

        final var exception = assertThrows(BadCredentialsException.class, () -> authenticationService.authenticate(username, password));

        assertEquals("Invalid username or password", exception.getMessage());
        verify(passwordEncoder, never()).matches(password, user.getPassword());
        verify(jwtService, never()).generateToken(username, user.getRole());
    }

    @Test
    void authenticate_shouldResetFailedLoginAttempts_whenPasswordIsCorrect() {
        final var username = "john.doe";
        final var password = "password123";
        final var token = "jwt-token";
        final var user = new UserEntity();
        user.setPassword("encodedPassword");
        user.setIsActive(true);
        user.setFailedLoginAttempts(3);
        user.setRole(Role.TRAINEE);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);
        when(passwordEncoder.matches(password, user.getPassword())).thenReturn(true);
        when(jwtService.generateToken(username, user.getRole())).thenReturn(token);

        authenticationService.authenticate(username, password);

        verify(userService).resetFailedLoginAttempts(username);
    }

    @Test
    void authenticate_shouldThrowException_whenUserDoesNotExist() {
        final var username = "unknown.user";
        final var password = "password123";
        when(userService.getUserEntityByUserName(username)).thenThrow(new EntityNotFoundException("User not found"));

        final var exception = assertThrows(BadCredentialsException.class, () -> authenticationService.authenticate(username, password));

        assertEquals("Invalid username or password", exception.getMessage());
        verify(userService, never()).registerFailedLoginAttempt(username);
        verify(jwtService, never()).generateToken(username, null);
    }

    @Test
    void changeLogin_shouldChangePassword_whenOldPasswordIsCorrect() {
        final var username = "john.doe";
        final var oldPassword = "oldPassword123";
        final var newPassword = "newPassword123";
        final var user = new UserEntity();
        user.setPassword("encodedPassword");
        user.setIsActive(true);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);
        when(passwordEncoder.matches(oldPassword, user.getPassword())).thenReturn(true);

        authenticationService.changeLogin(username, oldPassword, newPassword);

        verify(userService).getUserEntityByUserName(username);
        verify(passwordEncoder).matches(oldPassword, user.getPassword());
        verify(userService).changePassword(username, newPassword);
    }

    @Test
    void changeLogin_shouldThrowException_whenOldPasswordIsIncorrect() {
        final var username = "john.doe";
        final var oldPassword = "wrongPassword";
        final var newPassword = "newPassword123";
        final var user = new UserEntity();
        user.setPassword("encodedPassword");
        user.setIsActive(true);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);
        when(passwordEncoder.matches(oldPassword, user.getPassword())).thenReturn(false);

        final var exception = assertThrows(BadCredentialsException.class, () -> authenticationService.changeLogin(username, oldPassword, newPassword));

        assertEquals("Invalid username or password", exception.getMessage());
        verify(userService, never()).changePassword(username, newPassword);
    }

    @Test
    void changeLogin_shouldThrowException_whenUserIsInactive() {
        final var username = "john.doe";
        final var oldPassword = "oldPassword123";
        final var newPassword = "newPassword123";
        final var user = new UserEntity();
        user.setPassword("encodedPassword");
        user.setIsActive(false);
        when(userService.getUserEntityByUserName(username)).thenReturn(user);

        final var exception = assertThrows(BadCredentialsException.class, () -> authenticationService.changeLogin(username, oldPassword, newPassword));

        assertEquals("Invalid username or password", exception.getMessage());
        verify(passwordEncoder, never()).matches(oldPassword, user.getPassword());
        verify(userService, never()).changePassword(username, newPassword);
    }
}
