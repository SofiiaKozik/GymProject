package com.task.gymproject.response;

import com.task.gymproject.dto.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response for training profile")
public class TrainingProfileResponseTrainee {
    @Schema(description = "Name of training", example = "Yoga Basics")
    private String trainingName;

    @Schema(description = "Date of training", example = "2024-06-15")
    private LocalDate trainingDate;

    @Schema(description = "Type of training", example = "YOGA")
    private TrainingType trainingType;

    @Schema(description = "Duration of training in minutes", example = "60")
    private int trainingDuration;

    @Schema(description = "Trainer name", example = "John.Doe")
    private String trainerName;
}
