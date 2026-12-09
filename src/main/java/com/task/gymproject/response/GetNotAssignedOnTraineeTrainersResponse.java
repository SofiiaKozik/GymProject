package com.task.gymproject.response;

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
@Schema(description = "Response for getting trainers not assigned to a trainee")
public class GetNotAssignedOnTraineeTrainersResponse {
    @Schema(description = "List of trainers not assigned to the trainee")
    private List<TrainerProfileResponse> trainers;
}
