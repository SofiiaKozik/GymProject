package com.task.gymproject.service.impl;

import com.task.gymproject.dto.User;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundExeption;
import com.task.gymproject.generator.PasswordGenerator;
import com.task.gymproject.mapper.UserMapper;
import com.task.gymproject.repository.jpa.UserRepository;
import com.task.gymproject.service.api.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Slf4j
@Component
@Validated
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final PasswordGenerator passwordGenerator;
    private final UserMapper userMapper;
    private final UserRepository userRepository;

    @Override
    public UserEntity initializeUser(final String firstName, final String lastName) {
        log.info("Creating user for: FirstName ={}, LastName={}", firstName, lastName);
        final var userEntity = new  UserEntity();
        userEntity.setId(UUID.randomUUID());
        userEntity.setFirstName(firstName);
        userEntity.setLastName(lastName);
        userEntity.setUsername(generateUsername(userEntity.getFirstName(), userEntity.getLastName()));
        userEntity.setPassword(passwordGenerator.generate());
        userEntity.setIsActive(true);
        log.info("User successfully created");

        return userRepository.save(userEntity);
    }

    @Override
    public UserEntity getUserEntityByUserName(final String userName) {
        log.info("Searching for user with UserName: {}", userName);
        final var userEntity = userRepository.findUserByUsername(userName)
                .orElseThrow(() -> {
                    log.warn("User with UserName {} was not found", userName);
                    throw new EntityNotFoundExeption("User with UserName " + userName + " was not found");
                });

        return userEntity;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void changePassword(final String userName) {
        log.info("Changing password for user with UserName: {}", userName);
        final var userEntity = getUserEntityByUserName(userName);
        userEntity.setPassword(passwordGenerator.generate());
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
        final var userEntity = userMapper.toUserEntity(user);

        return userRepository.save(userEntity);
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
