package com.task.gymproject.service.api;

import jakarta.validation.constraints.NotBlank;

public interface AuthenticationService {

    String authenticate(@NotBlank final String username, @NotBlank final String password);

    void changeLogin(@NotBlank final String username,
                     @NotBlank final String oldPassword,
                     @NotBlank final String newPassword);
}
