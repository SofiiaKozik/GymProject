package com.task.gymproject.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for updating a trainer's list of trainees")
public class UpdateTraneesTrainerListRequest {
    @NotBlank
    @Schema(description = "Trainee username",
            example = "Jane.Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotNull
    @Schema(description = "List of trainer usernames",
            example = "[\"Jane.Doe\", \"John.Smith\"]",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> trainersUsernames;
}
