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
@Schema(description = "Request for getting user profile")
public class GetUserProfileRequest {
    @NotBlank
    @Schema(description = "Username of the user",
            example = "Jane.Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

}
