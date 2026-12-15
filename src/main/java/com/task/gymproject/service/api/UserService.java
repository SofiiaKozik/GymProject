package com.task.gymproject.service.api;

import com.task.gymproject.dto.User;
import com.task.gymproject.entity.UserEntity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public interface UserService {

    UserEntity initializeUser(@NotBlank final String firstName,
                              @NotBlank final String lastName);

    UserEntity getUserEntityByUserName(@NotBlank final String userName);

    void changePassword(String userName, String newPassword);

    void isActiveChange(@NotBlank final String userName);

    UserEntity updateUser(@Valid final User user);

}
