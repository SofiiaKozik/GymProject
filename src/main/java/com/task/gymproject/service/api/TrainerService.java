package com.task.gymproject.service.api;

import com.task.gymproject.dto.Trainer;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.request.UpdateTrainerProfileRequest;
import com.task.gymproject.response.GetTrainerProfileResponse;
import com.task.gymproject.response.TraineeProfileResponse;
import com.task.gymproject.response.UpdateTrainerResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface TrainerService {

    Trainer createTrainer(@NotBlank final String firstName,
                          @NotBlank final String lastName,
                          @NotNull final TrainingType specialization);

    Trainer getTrainerByUserName(@NotBlank final String userName);

    Trainer updateTrainer(@Valid final Trainer trainer);

    TrainerEntity getTrainerEntityByUsername(@NotBlank final String userName);

    List<TraineeProfileResponse> getTrainerTrainees(@NotBlank final String trainerUsername);

    GetTrainerProfileResponse getTrainerProfile(@NotBlank final String username);

    UpdateTrainerResponse updateTrainerProfile(@NotBlank final String username,
                                               @NotNull final UpdateTrainerProfileRequest request);
}
