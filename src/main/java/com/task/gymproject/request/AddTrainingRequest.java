package com.task.gymproject.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for adding training")
public class AddTrainingRequest {
    @NotBlank
    @Schema(description = "Trainer username",
            example = "Jack.Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String trainerUsername;

    @NotBlank
    @Schema(description = "Trainee username",
            example = "Jane.Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String traineeUsername;

    @NotBlank
    @Schema(description = "Training name",
            example = "Yoga Session",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String trainingName;

    @NotNull
    @Schema(description = "Date for the training",
            example = "2024-06-01",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate trainingDate;

    @NotNull
    @Positive
    @Schema(description = "Training duration in minutes",
            example = "60",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer trainingDuration;

}
