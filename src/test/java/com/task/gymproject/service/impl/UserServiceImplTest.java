package com.task.gymproject.service.impl;

import com.task.gymproject.dto.User;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.generator.PasswordGenerator;
import com.task.gymproject.mapper.UserMapper;
import com.task.gymproject.repository.jpa.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private PasswordGenerator passwordGenerator;

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void initializeUser_shouldCreateAndSaveUser() {
        final var firstName = "John";
        final var lastName = "Doe";
        final var username = "John.Doe";
        final var password = "generatedPassword";
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());
        when(passwordGenerator.generate()).thenReturn(password);
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        final var result = userService.initializeUser(firstName, lastName);

        assertEquals(firstName, result.getFirstName());
        assertEquals(lastName, result.getLastName());
        assertEquals(username, result.getUsername());
        assertEquals(password, result.getPassword());
        assertTrue(result.getIsActive());
        verify(passwordGenerator).generate();
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void initializeUser_shouldGenerateUniqueUsername() {
        final var firstName = "John";
        final var lastName = "Doe";
        when(userRepository.findUserByUsername("John.Doe")).thenReturn(Optional.of(new UserEntity()));
        when(userRepository.findUserByUsername("John.Doe1")).thenReturn(Optional.of(new UserEntity()));
        when(userRepository.findUserByUsername("John.Doe2")).thenReturn(Optional.empty());
        when(passwordGenerator.generate()).thenReturn("password");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        final var result = userService.initializeUser(firstName, lastName);

        assertEquals("John.Doe2", result.getUsername());
        verify(userRepository).findUserByUsername("John.Doe");
        verify(userRepository).findUserByUsername("John.Doe1");
        verify(userRepository).findUserByUsername("John.Doe2");
    }

    @Test
    void getUserEntityByUserName_shouldReturnUser() {
        final var username = "john.doe";
        final var expectedUser = new UserEntity();
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(expectedUser));
        final var result = userService.getUserEntityByUserName(username);

        assertSame(expectedUser, result);
        verify(userRepository).findUserByUsername(username);
    }

    @Test
    void getUserEntityByUserName_shouldThrowExceptionWhenUserNotFound() {
        final var username = "unknown.user";
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.getUserEntityByUserName(username));
        verify(userRepository).findUserByUsername(username);
    }

    @Test
    void changePassword_shouldSaveNewPassword() {
        final var username = "john.doe";
        final var newPassword = "newPassword123";
        final var userEntity = new UserEntity();
        userEntity.setPassword("oldPassword");
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(userEntity));
        when(userRepository.save(userEntity)).thenReturn(userEntity);
        userService.changePassword(username, newPassword);

        assertEquals(newPassword, userEntity.getPassword());
        verify(userRepository).findUserByUsername(username);
        verify(userRepository).save(userEntity);
        verifyNoInteractions(passwordGenerator);
    }

    @Test
    void isActiveChange_shouldDeactivateActiveUser() {
        final var username = "john.doe";
        final var userEntity = new UserEntity();
        userEntity.setIsActive(true);
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(userEntity));
        userService.isActiveChange(username);

        assertFalse(userEntity.getIsActive());
        verify(userRepository).save(userEntity);
    }

    @Test
    void isActiveChange_shouldActivateInactiveUser() {
        final var username = "john.doe";
        final var userEntity = new UserEntity();
        userEntity.setIsActive(false);
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(userEntity));
        userService.isActiveChange(username);

        assertTrue(userEntity.getIsActive());
        verify(userRepository).save(userEntity);
    }

    @Test
    void updateUser_shouldMapAndSaveUser() {
        final var user = new User();
        final var userEntity = new UserEntity();
        when(userMapper.toUserEntity(user)).thenReturn(userEntity);
        when(userRepository.save(userEntity)).thenReturn(userEntity);
        final var result = userService.updateUser(user);

        assertSame(userEntity, result);
        verify(userMapper).toUserEntity(user);
        verify(userRepository).save(userEntity);
    }

    @Test
    void changePassword_shouldThrowExceptionWhenUserNotFound() {
        final var username = "unknown.user";
        final var newPassword = "newPassword123";
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.changePassword(username, newPassword));
        verify(userRepository).findUserByUsername(username);
        verify(userRepository, never()).save(any(UserEntity.class));
        verifyNoInteractions(passwordGenerator);
    }

    @Test
    void isActiveChange_shouldThrowExceptionWhenUserNotFound() {
        final var username = "unknown.user";
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.isActiveChange(username));
        verify(userRepository).findUserByUsername(username);
        verify(userRepository, never()).save(any(UserEntity.class));
    }

}
