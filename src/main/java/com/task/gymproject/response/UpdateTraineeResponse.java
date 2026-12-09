package com.task.gymproject.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response for updating trainee profile")
public class UpdateTraineeResponse {
    @Schema(description = "Username of trainee", example = "Jane.Doe")
    private String userName;

    @Schema(description = "First name of trainee", example = "Jane")
    private String firstName;

    @Schema(description = "Last name of trainee", example = "Doe")
    private String lastName;

    @Schema(description = "Date of birth of trainee", example = "1990-01-01")
    private LocalDate dateOfBirth;

    @Schema(description = "Address of trainee", example = "123 Main St, Springfield")
    private String address;

    @Schema(description = "Active status of trainee", example = "true")
    private Boolean active;

    @Schema(description = "List of trainers associated with the trainee")
    private List<TrainerProfileResponse> trainers;
}
