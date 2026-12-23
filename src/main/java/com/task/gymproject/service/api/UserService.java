package com.task.gymproject.service.api;

import com.task.gymproject.dto.InitializedUser;
import com.task.gymproject.dto.User;
import com.task.gymproject.entity.Role;
import com.task.gymproject.entity.UserEntity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public interface UserService {

    InitializedUser initializeUser(@NotBlank final String firstName,
                                   @NotBlank final String lastName,
                                   @NotNull Role role);

    UserEntity getUserEntityByUserName(@NotBlank final String userName);

    void changePassword(String userName, String newPassword);

    void isActiveChange(@NotBlank final String userName);

    UserEntity updateUser(@Valid final User user);

    void registerFailedLoginAttempt(@NotBlank final String username);

    void resetFailedLoginAttempts(@NotBlank final String username);

}
