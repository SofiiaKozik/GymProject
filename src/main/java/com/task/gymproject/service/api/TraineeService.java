package com.task.gymproject.service.api;

import com.task.gymproject.dto.Trainee;
import com.task.gymproject.dto.Trainer;
import com.task.gymproject.entity.TraineeEntity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;
import java.util.List;

public interface TraineeService {

    Trainee createTrainee(@NotBlank final String firstName,
                          @NotBlank final String lastName,
                          @Past final LocalDate dateOfBirth,
                          final String address);

    Trainee getTraineeByUserName(@NotBlank final String userName);

    void deleteTrainee(@NotBlank final String userName);

    TraineeEntity getTraineeEntityByUsername(@NotBlank final String userName);

    List<Trainer> updateTrainersList(@NotBlank final String traineeUsername,
                                     final List<Trainer> trainers);

    Trainee updateTrainee(@Valid final Trainee trainee);

    List<Trainer> getNotAssignedTrainers(@NotBlank final String traineeUsername);
}
