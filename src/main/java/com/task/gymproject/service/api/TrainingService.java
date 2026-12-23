package com.task.gymproject.service.api;

import com.task.gymproject.dto.TraineeTrainingCriteria;
import com.task.gymproject.dto.TrainerTrainingCriteria;
import com.task.gymproject.dto.Training;
import com.task.gymproject.request.GetTraineeTrainingListRequest;
import com.task.gymproject.request.GetTrainerTrainingListRequest;
import com.task.gymproject.response.GetTrainingListResponseTrainee;
import com.task.gymproject.response.GetTrainingListResponseTrainer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.util.List;

public interface TrainingService {

    void createTraining(@Valid final Training training);

    List<Training> getTraineeTrainings(@NotBlank final String username,
                                       @NotNull final TraineeTrainingCriteria criteria);

    List<Training> getTrainerTrainings(@NotBlank final String username,
                                       @NotNull final TrainerTrainingCriteria criteria);

    GetTrainingListResponseTrainee getTraineeTrainingList(@NotBlank final String username,
                                                          @NotNull final GetTraineeTrainingListRequest request);

    GetTrainingListResponseTrainer getTrainerTrainingList(@NotBlank final String username,
                                                          @NotNull final GetTrainerTrainingListRequest request);
}
