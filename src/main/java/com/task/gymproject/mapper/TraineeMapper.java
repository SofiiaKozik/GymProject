package com.task.gymproject.mapper;

import com.task.gymproject.dto.Trainee;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.request.UpdateTraineeProfileRequest;
import com.task.gymproject.response.GetTraineeProfileResponse;
import com.task.gymproject.response.TraineeProfileResponse;
import com.task.gymproject.response.TrainerProfileResponse;
import com.task.gymproject.response.UpdateTraineeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TraineeMapper {

    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "active", source = "user.isActive")
    Trainee toTrainee(final TraineeEntity traineeEntity);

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
    TraineeEntity toTraineeEntity(final Trainee trainee);

    @Mapping(target = "trainers", source = "trainers")
    GetTraineeProfileResponse toGetTraineeProfileResponse(final Trainee trainee,
            final List<TrainerProfileResponse> trainers);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "active", source = "isActive")
    Trainee toTrainee(final UpdateTraineeProfileRequest request);

    @Mapping(target = "userName", source = "trainee.username")
    @Mapping(target = "trainers", source = "trainers")
    UpdateTraineeResponse toUpdateTraineeResponse(final Trainee trainee, final List<TrainerProfileResponse> trainers);

    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    TraineeProfileResponse toTraineeProfileResponse(final TraineeEntity traineeEntity);
}
