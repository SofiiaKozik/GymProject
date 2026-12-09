package com.task.gymproject.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for updating a trainee profile")
public class UpdateTraineeProfileRequest {
    @NotBlank
    @Schema(description = "Trainee username",
            example = "Jane.Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotBlank
    @Schema(description = "Trainee first name",
            example = "Jane",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String firstName;

    @NotBlank
    @Schema(description = "Trainee last name",
            example = "Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String lastName;

    @Past
    @Schema(description = "Trainee date of birth",
            example = "1995-05-20",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private LocalDate dateOfBirth;

    @Schema(description = "Trainee address",
            example = "32A Khreshchatyk, Kyiv, Ukraine",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String address;

    @NotNull
    @Schema(description = "Is Trainee Active",
            example = "true",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isActive;
}
