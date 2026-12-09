package com.task.gymproject.response;

import com.task.gymproject.dto.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response for updating trainer profile")
public class UpdateTrainerResponse {
    @Schema(description = "Username of trainer", example = "Jane.Doe")
    private String username;

    @Schema(description = "First name of trainer", example = "Jane")
    private String firstName;

    @Schema(description = "Last name of trainer", example = "Doe")
    private String lastName;

    @Schema(description = "Specialization of trainer", example = "YOGA")
    private TrainingType specialization;

    @Schema(description = "Active status of trainer", example = "true")
    private Boolean active;

    @Schema(description = "List of trainees associated with the trainer")
    private List<TraineeProfileResponse> trainees;
}
