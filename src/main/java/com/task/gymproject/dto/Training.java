package com.task.gymproject.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Training {

    private UUID id;

    @NotNull(message = "Trainee ID is required")
    private UUID traineeId;

    @NotNull(message = "Trainer ID is required")
    private UUID trainerId;

    @NotBlank(message = "Training name is required")
    private String trainingName;

    @NotNull(message = "Training type is required")
    private TrainingType trainingType;

    @NotNull(message = "Training date is required")
    private LocalDate trainingDate;

    @Positive(message = "Training duration must be a positive number")
    private int duration;

}
