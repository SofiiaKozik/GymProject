package com.task.gymproject.service.api;

import com.task.gymproject.dto.Trainer;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainerEntity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public interface TrainerService {

    Trainer createTrainer(@NotBlank final String firstName,
                          @NotBlank final String lastName,
                          @NotNull final TrainingType specialization);

    Trainer getTrainerByUserName(@NotBlank final String userName);

    Trainer updateTrainer(@Valid final Trainer trainer);

    TrainerEntity getTrainerEntityByUsername(@NotBlank final String userName);
}
