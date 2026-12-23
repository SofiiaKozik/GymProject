package com.task.gymproject.mapper;

import com.task.gymproject.dto.Trainer;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.request.UpdateTrainerProfileRequest;
import com.task.gymproject.response.GetTrainerProfileResponse;
import com.task.gymproject.response.TraineeProfileResponse;
import com.task.gymproject.response.TrainerProfileResponse;
import com.task.gymproject.response.UpdateTrainerResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TrainerMapper {

    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "active", source = "user.isActive")
    @Mapping(target = "specialization", source = "trainingType.trainingTypeName")
    Trainer toTrainer(final TrainerEntity trainerEntity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", ignore = true)
    @Mapping(target = "user.firstName", source = "firstName")
    @Mapping(target = "user.lastName", source = "lastName")
    @Mapping(target = "user.username", source = "username")
    @Mapping(target = "user.password", source = "password")
    @Mapping(target = "user.isActive", source = "active")
    @Mapping(target = "user.role", ignore = true)
    @Mapping(target = "user.failedLoginAttempts", ignore = true)
    @Mapping(target = "user.lockedUntil", ignore = true)
    @Mapping(target = "trainingType", ignore = true)
    TrainerEntity toTrainerEntity(final Trainer trainer);

    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "specialization", source = "trainingType.trainingTypeName")
    TrainerProfileResponse toTrainerProfileResponse(final TrainerEntity trainer);

    TrainerProfileResponse toTrainerProfileResponse(final Trainer trainer);

    @Mapping(target = "trainees", source = "trainees")
    GetTrainerProfileResponse toGetTrainerProfileResponse(final Trainer trainer,
                                                          final List<TraineeProfileResponse> trainees);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "active", source = "isActive")
    @Mapping(target = "specialization", source = "trainingType")
    Trainer toTrainer(final UpdateTrainerProfileRequest request);

    @Mapping(target = "username", source = "trainer.username")
    @Mapping(target = "trainees", source = "trainees")
    UpdateTrainerResponse toUpdateTrainerResponse(final Trainer trainer, final List<TraineeProfileResponse> trainees);
}
