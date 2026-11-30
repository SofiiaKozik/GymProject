package com.task.gymproject.mapper;

import com.task.gymproject.dto.Training;
import com.task.gymproject.entity.TrainingEntity;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        uses = {TrainingTypeMapper.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface TrainingMapper {
    @Mapping(source = "trainee.id", target = "traineeId")
    @Mapping(source = "trainer.id", target = "trainerId")
    @Mapping(source = "trainingDuration", target = "duration")
    Training toTraining(final TrainingEntity trainingEntity);

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "traineeId", target = "trainee.id")
    @Mapping(source = "trainerId", target = "trainer.id")
    @Mapping(source = "duration", target = "trainingDuration")
    TrainingEntity toTrainingEntity(final Training training);
}
