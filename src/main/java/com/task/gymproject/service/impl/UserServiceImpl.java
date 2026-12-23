package com.task.gymproject.service.impl;

import com.task.gymproject.dto.InitializedUser;
import com.task.gymproject.dto.User;
import com.task.gymproject.entity.Role;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.generator.PasswordGenerator;
import com.task.gymproject.mapper.UserMapper;
import com.task.gymproject.repository.jpa.UserRepository;
import com.task.gymproject.service.api.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Component
@Validated
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final PasswordGenerator passwordGenerator;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public InitializedUser initializeUser(final String firstName,
                                          final String lastName,
                                          final Role role) {
        log.info("Creating user for: FirstName ={}, LastName={}", firstName, lastName);
        final var userEntity = new  UserEntity();
        userEntity.setFirstName(firstName);
        userEntity.setLastName(lastName);
        userEntity.setUsername(generateUsername(userEntity.getFirstName(), userEntity.getLastName()));
        final var rawPassword = passwordGenerator.generate();
        userEntity.setPassword(passwordEncoder.encode(rawPassword));
        userEntity.setIsActive(true);
        userEntity.setRole(role);
        final var savedUser = userRepository.save(userEntity);
        log.info("User successfully created");

        return new InitializedUser(savedUser, rawPassword);
    }

    @Override
    public UserEntity getUserEntityByUserName(final String userName) {
        log.info("Searching for user with UserName: {}", userName);
        final var userEntity = userRepository.findUserByUsername(userName)
                .orElseThrow(() -> {
                    log.warn("User with UserName {} was not found", userName);
                    throw new EntityNotFoundException("User with UserName " + userName + " was not found");
                });

        return userEntity;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void changePassword(final String userName, final String newPassword) {
        log.info("Changing password for user with UserName: {}", userName);
        final var userEntity = getUserEntityByUserName(userName);
        userEntity.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(userEntity);
        log.info("Password successfully changed for user with UserName: {}", userName);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void isActiveChange(final String userName) {
        log.info("Checking if user with UserName: {} is active", userName);
        final var userEntity = getUserEntityByUserName(userName);
        userEntity.setIsActive(!userEntity.getIsActive());
        userRepository.save(userEntity);
        log.info("User with UserName: {} status changed to {}", userName, userEntity.getIsActive());
    }

    @Override
    public UserEntity updateUser(final User user) {
        final var userEntity = getUserEntityByUserName(user.getUsername());
        userEntity.setFirstName(user.getFirstName());
        userEntity.setLastName(user.getLastName());
        userEntity.setIsActive(user.getActive());

        return userRepository.save(userEntity);
    }

    @Override
    @Transactional
    public void registerFailedLoginAttempt(final String username) {
        final var now = Instant.now();
        final var updatedRows = userRepository.incrementFailedLoginAttempts(username, now);
        if (updatedRows == 0) {
            log.warn("Failed login attempt rejected for locked user: {}", username);
            return;
        }
        final var lockedUntil = now.plus(5, ChronoUnit.MINUTES);
        final var lockedRows = userRepository.lockUser(username, lockedUntil);
        if (lockedRows > 0) {
            log.warn("User {} has been locked due to failed login attempts", username);
        }
    }


    @Override
    @Transactional
    public void resetFailedLoginAttempts(final String username) {
        userRepository.resetFailedLoginAttempts(username);
    }

    private String generateUsername(final String firstName, final String lastName) {
        final var base = firstName + "." + lastName;
        if (!isUsernameTaken(base)) {
            return base;
        }
        var counter = 1;
        while (isUsernameTaken(base + counter)) {
            counter++;
        }

        return base + counter;
    }

    private boolean isUsernameTaken(final String username) {
        return userRepository.findUserByUsername(username).isPresent();
    }
}
