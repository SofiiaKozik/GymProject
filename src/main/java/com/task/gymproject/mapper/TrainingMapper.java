package com.task.gymproject.mapper;

import com.task.gymproject.dto.TraineeTrainingCriteria;
import com.task.gymproject.dto.TrainerTrainingCriteria;
import com.task.gymproject.dto.Training;
import com.task.gymproject.entity.TrainingEntity;
import com.task.gymproject.request.AddTrainingRequest;
import com.task.gymproject.request.GetTraineeTrainingListRequest;
import com.task.gymproject.request.GetTrainerTrainingListRequest;
import com.task.gymproject.response.TrainingProfileResponseTrainee;
import com.task.gymproject.response.TrainingProfileResponseTrainer;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        uses = {TrainingTypeMapper.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface TrainingMapper {
    @Mapping(source = "trainee.user.username", target = "traineeUsername")
    @Mapping(source = "trainer.user.username", target = "trainerUsername")
    @Mapping(source = "trainingDuration", target = "duration")
    Training toTraining(final TrainingEntity trainingEntity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trainee", ignore = true)
    @Mapping(target = "trainer", ignore = true)
    @Mapping(target = "trainingType", ignore = true)
    @Mapping(source = "duration", target = "trainingDuration")
    TrainingEntity toTrainingEntity(final Training training);

    TraineeTrainingCriteria toTraineeTrainingCriteria(final GetTraineeTrainingListRequest request);

    TrainerTrainingCriteria toTrainerTrainingCriteria(final GetTrainerTrainingListRequest request);

    @Mapping(target = "trainingType", source = "trainer.trainingType.trainingTypeName")
    @Mapping(target = "trainerName", source = "trainer.user.username")
    TrainingProfileResponseTrainee toTrainingProfileResponseTrainee(final TrainingEntity training);

    @Mapping(target = "trainingType", source = "trainer.trainingType.trainingTypeName")
    @Mapping(target = "traineeName", source = "trainee.user.username")
    TrainingProfileResponseTrainer toTrainingProfileResponseTrainer(final TrainingEntity training);

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "trainingDuration", target = "duration")
    Training toTraining(final AddTrainingRequest request);
}
