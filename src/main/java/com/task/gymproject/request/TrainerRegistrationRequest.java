package com.task.gymproject.request;

import com.task.gymproject.dto.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for registering a new trainer")
public class TrainerRegistrationRequest {
    @NotBlank
    @Schema(description = "Trainer first name",
            example = "Jane",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String firstName;

    @NotBlank
    @Schema(description = "Trainer last name",
            example = "Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String lastName;

    @NotNull
    @Schema(description = "Trainer Specialization",
            example = "BARRE",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private TrainingType trainingType;
}
