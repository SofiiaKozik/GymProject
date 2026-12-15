package com.task.gymproject.request;

import com.task.gymproject.dto.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for getting a trainee's list of trainings")
public class GetTraineeTrainingListRequest {
    @NotBlank
    @Schema(description = "Trainee username",
            example = "Jane.Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "Start date for the training list",
            example = "2024-06-01",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private LocalDate fromDate;

    @Schema(description = "End date for the training list",
            example = "2024-07-01",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private LocalDate toDate;

    @Schema(description = "Trainer username",
            example = "Jack.Doe",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String trainerUsername;

    @Schema(description = "Training Specialization",
            example = "BARRE",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private TrainingType trainingType;
}
