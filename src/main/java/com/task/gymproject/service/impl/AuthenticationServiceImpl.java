package com.task.gymproject.service.impl;

import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.security.JwtService;
import com.task.gymproject.service.api.AuthenticationService;
import com.task.gymproject.service.api.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@AllArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public String authenticate(final String username, final String password) {
        log.info("Authenticating user: {}", username);
        final var user = getUserForAuthentication(username);
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        final var now = Instant.now();
        final var lockedUntil = user.getLockedUntil();
        if (lockedUntil != null && lockedUntil.isAfter(now)) {
            log.warn("Login attempt for locked user: {}", username);
            throw new BadCredentialsException("Invalid username or password");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            userService.registerFailedLoginAttempt(username);
            throw new BadCredentialsException("Invalid username or password");
        }
        if (user.getFailedLoginAttempts() > 0 || lockedUntil != null) {
            userService.resetFailedLoginAttempts(username);
        }
        log.info("User successfully authenticated: {}", username);

        return jwtService.generateToken(username, user.getRole());
    }

    @Override
    public void changeLogin(final String username,
                            final String oldPassword,
                            final String newPassword) {
        log.info("Changing login credentials for user: {}", username);
        final var user = userService.getUserEntityByUserName(username);
        if (!user.getIsActive() || !passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        userService.changePassword(username, newPassword);
        log.info("Login credentials successfully changed for user: {}", username);
    }

    private UserEntity getUserForAuthentication(final String username) {
        try {
            return userService.getUserEntityByUserName(username);
        } catch (EntityNotFoundException exception) {
            throw new BadCredentialsException("Invalid username or password");
        }
    }
}
