package com.task.gymproject.service.api;

import com.task.gymproject.dto.TraineeTrainingCriteria;
import com.task.gymproject.dto.TrainerTrainingCriteria;
import com.task.gymproject.dto.Training;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public interface TrainingService {

    void createTraining(@Valid final Training training);

    List<Training> getTraineeTrainings(@NotBlank final String username,
                                       @NotBlank final TraineeTrainingCriteria criteria);

    List<Training> getTrainerTrainings(@NotBlank final String username,
                                       @NotBlank final TrainerTrainingCriteria criteria);

}
