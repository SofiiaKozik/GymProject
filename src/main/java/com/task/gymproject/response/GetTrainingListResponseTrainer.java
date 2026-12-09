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
@Schema(description = "Response for getting training list")
public class GetTrainingListResponseTrainer {

    @Schema(description = "List of training profiles")
    private List<TrainingProfileResponseTrainer> trainingProfiles;
}
