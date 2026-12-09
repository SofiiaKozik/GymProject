package com.task.gymproject.request;

import com.task.gymproject.dto.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.ReadOnlyProperty;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for updating a trainer profile")
public class UpdateTrainerProfileRequest {
    @NotBlank
    @Schema(description = "Trainer username",
            example = "Jane.Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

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
    @ReadOnlyProperty
    @Schema(description = "Trainer Specialization",
            example = "BARRE",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private TrainingType trainingType;

    @NotNull
    @Schema(description = "Is Trainee Active",
            example = "true",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isActive;

}
