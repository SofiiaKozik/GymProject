package com.task.gymproject.service.impl;

import com.task.gymproject.service.api.AuthenticationService;
import com.task.gymproject.service.api.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserService userService;

    @Override
    public void authenticate(final String username, final String password) {
        log.info("Authenticating user: {}", username);
        final var user = userService.getUserEntityByUserName(username);
        if (!password.equals(user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        log.info("User successfully authenticated: {}", username);
    }

    @Override
    public void changeLogin(final String username,
                            final String oldPassword,
                            final String newPassword) {
        log.info("Changing login credentials for user: {}", username);
        final var user = userService.getUserEntityByUserName(username);
        if (!oldPassword.equals(user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        userService.changePassword(username, newPassword);
        log.info("Login credentials successfully changed for user: {}", username);
    }
}
