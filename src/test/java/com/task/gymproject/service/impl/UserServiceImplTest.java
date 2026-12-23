package com.task.gymproject.service.impl;

import com.task.gymproject.dto.User;
import com.task.gymproject.entity.Role;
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
import org.springframework.security.crypto.password.PasswordEncoder;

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

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void initializeUser_shouldCreateAndSaveUser() {
        final var firstName = "John";
        final var lastName = "Doe";
        final var username = "John.Doe";
        final var rawPassword = "generatedPassword";
        final var encodedPassword = "encodedPassword";
        final var role = Role.TRAINEE;
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());
        when(passwordGenerator.generate()).thenReturn(rawPassword);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        final var result = userService.initializeUser(firstName, lastName, role);

        assertEquals(firstName, result.userEntity().getFirstName());
        assertEquals(lastName, result.userEntity().getLastName());
        assertEquals(username, result.userEntity().getUsername());
        assertEquals(encodedPassword, result.userEntity().getPassword());
        assertEquals(rawPassword, result.rawPassword());
        assertTrue(result.userEntity().getIsActive());
        assertEquals(role, result.userEntity().getRole());
        verify(passwordGenerator).generate();
        verify(passwordEncoder).encode(rawPassword);
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void initializeUser_shouldGenerateUniqueUsername() {
        final var firstName = "John";
        final var lastName = "Doe";
        final var role = Role.TRAINEE;
        when(userRepository.findUserByUsername("John.Doe")).thenReturn(Optional.of(new UserEntity()));
        when(userRepository.findUserByUsername("John.Doe1")).thenReturn(Optional.of(new UserEntity()));
        when(userRepository.findUserByUsername("John.Doe2")).thenReturn(Optional.empty());
        when(passwordGenerator.generate()).thenReturn("password");
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        final var result = userService.initializeUser(firstName, lastName, role);

        assertEquals("John.Doe2", result.userEntity().getUsername());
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
    void changePassword_shouldSaveEncodedPassword() {
        final var username = "john.doe";
        final var newPassword = "newPassword123";
        final var encodedPassword = "encodedPassword";
        final var userEntity = new UserEntity();
        userEntity.setPassword("oldPassword");
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(userEntity));
        when(passwordEncoder.encode(newPassword)).thenReturn(encodedPassword);
        when(userRepository.save(userEntity)).thenReturn(userEntity);
        userService.changePassword(username, newPassword);

        assertEquals(encodedPassword, userEntity.getPassword());
        verify(userRepository).findUserByUsername(username);
        verify(passwordEncoder).encode(newPassword);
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
    void updateUser_shouldUpdateAndSaveUser() {
        final var username = "john.doe";
        final var user = new User();
        user.setUsername(username);
        user.setFirstName("John");
        user.setLastName("Smith");
        user.setActive(false);
        final var userEntity = new UserEntity();
        userEntity.setUsername(username);
        userEntity.setPassword("encodedPassword");
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(userEntity));
        when(userRepository.save(userEntity)).thenReturn(userEntity);
        final var result = userService.updateUser(user);

        assertSame(userEntity, result);
        assertEquals("John", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertFalse(result.getIsActive());
        assertEquals("encodedPassword", result.getPassword());
        verify(userRepository).findUserByUsername(username);
        verify(userRepository).save(userEntity);
        verifyNoInteractions(userMapper);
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
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void isActiveChange_shouldThrowExceptionWhenUserNotFound() {
        final var username = "unknown.user";
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.isActiveChange(username));
        verify(userRepository).findUserByUsername(username);
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void registerFailedLoginAttempt_shouldIncrementAndLockUser() {
        final var username = "john.doe";
        final var now = java.time.Instant.now();
        when(userRepository.incrementFailedLoginAttempts(eq(username), any())).thenReturn(1);
        when(userRepository.lockUser(eq(username), any())).thenReturn(1);
        userService.registerFailedLoginAttempt(username);

        verify(userRepository).incrementFailedLoginAttempts(eq(username), any());
        verify(userRepository).lockUser(eq(username), any());
    }

    @Test
    void registerFailedLoginAttempt_shouldNotLockUserWhenIncrementFails() {
        final var username = "john.doe";
        when(userRepository.incrementFailedLoginAttempts(eq(username), any())).thenReturn(0);
        userService.registerFailedLoginAttempt(username);

        verify(userRepository).incrementFailedLoginAttempts(eq(username), any());
        verify(userRepository, never()).lockUser(eq(username), any());
    }

    @Test
    void resetFailedLoginAttempts_shouldResetAttempts() {
        final var username = "john.doe";
        userService.resetFailedLoginAttempts(username);

        verify(userRepository).resetFailedLoginAttempts(username);
    }
}
