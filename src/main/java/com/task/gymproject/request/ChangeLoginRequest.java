package com.task.gymproject.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for changing login")
public class ChangeLoginRequest {
    @NotBlank
    @Schema(description = "Username of the user",
            example = "Jane.Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotBlank
    @Schema(description = "Old password of the user",
            example = "password123",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String oldPassword;

    @NotBlank
    @Schema(description = "New password of the user",
            example = "password456",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String newPassword;
}
