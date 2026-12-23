package com.task.gymproject.service.api;

import com.task.gymproject.dto.Trainee;
import com.task.gymproject.dto.Trainer;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.request.UpdateTraineeProfileRequest;
import com.task.gymproject.response.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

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
                                     @NotNull final List<String> trainersUsernames);

    Trainee updateTrainee(@Valid final Trainee trainee);

    List<TrainerProfileResponse> getTraineeTrainers(@NotBlank final String traineeUsername);

    List<Trainer> getNotAssignedTrainers(@NotBlank final String traineeUsername);

    void addTrainer(@NotBlank final String traineeUsername, @NotNull final TrainerEntity trainer);

    GetTraineeProfileResponse getTraineeProfile(@NotBlank final String username);

    UpdateTraineeResponse updateTraineeProfile(@NotBlank final String username, @Valid final UpdateTraineeProfileRequest request);

    GetNotAssignedOnTraineeTrainersResponse getNotAssignedTrainersResponse(@NotBlank final String username);

    UpdateTraineesTrainersListResponse updateTraineeTrainers(@NotBlank final String username, @NotNull final List<String> trainersUsernames);
}
