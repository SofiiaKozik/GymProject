package com.task.gymproject.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response for getting training type profile")
public class TrainingTypeProfileResponse {
    @Schema(description = "Training type", example = "YOGA")
    private String trainingType;

    @Schema(description = "Training type ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID trainingTypeId;
}
