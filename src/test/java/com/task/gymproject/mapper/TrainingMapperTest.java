package com.task.gymproject.mapper;

import com.task.gymproject.dto.Training;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.entity.TrainingEntity;
import com.task.gymproject.entity.TrainingTypesEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TrainingMapperTest {

    private final TrainingTypeMapper trainingTypeMapper = Mappers.getMapper(TrainingTypeMapper.class);

    private final TrainingMapper mapper = new TrainingMapperImpl(trainingTypeMapper);

    @Test
    void mapsEntityToTraining() {
        final var trainingId = UUID.randomUUID();
        final var traineeId = UUID.randomUUID();
        final var trainerId = UUID.randomUUID();
        final var trainee = new TraineeEntity();
        trainee.setId(traineeId);
        final var trainer = new TrainerEntity();
        trainer.setId(trainerId);
        final var trainingType = new TrainingTypesEntity();
        trainingType.setId(UUID.randomUUID());
        trainingType.setTrainingTypeName("FITNESS");
        final var entity = new TrainingEntity();
        entity.setId(trainingId);
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);
        entity.setTrainingName("Morning workout");
        entity.setTrainingType(trainingType);
        entity.setTrainingDate(LocalDate.of(2026, 11, 24));
        entity.setTrainingDuration(60);
        final var training = mapper.toTraining(entity);

        assertEquals(trainingId, training.getId());
        assertEquals(traineeId, training.getTraineeId());
        assertEquals(trainerId, training.getTrainerId());
        assertEquals("Morning workout", training.getTrainingName());
        assertEquals(TrainingType.FITNESS, training.getTrainingType());
        assertEquals(entity.getTrainingDate(), training.getTrainingDate());
        assertEquals(60, training.getDuration());
    }

    @Test
    void mapsTrainingToNewEntity() {
        final var traineeId = UUID.randomUUID();
        final var trainerId = UUID.randomUUID();
        final var training = new Training();
        training.setId(UUID.randomUUID());
        training.setTraineeId(traineeId);
        training.setTrainerId(trainerId);
        training.setTrainingName("Evening yoga");
        training.setTrainingType(TrainingType.YOGA);
        training.setTrainingDate(LocalDate.of(2026, 11, 24));
        training.setDuration(45);
        final var entity = mapper.toTrainingEntity(training);

        assertNull(entity.getId());
        assertNotNull(entity.getTrainee());
        assertEquals(traineeId, entity.getTrainee().getId());
        assertNotNull(entity.getTrainer());
        assertEquals(trainerId, entity.getTrainer().getId());
        assertEquals("Evening yoga", entity.getTrainingName());
        assertNotNull(entity.getTrainingType());
        assertEquals("YOGA", entity.getTrainingType().getTrainingTypeName());
        assertEquals(training.getTrainingDate(), entity.getTrainingDate());
        assertEquals(45, entity.getTrainingDuration());
    }

    @Test
    void mapsNullInputsToNull() {
        assertNull(mapper.toTraining(null));
        assertNull(mapper.toTrainingEntity(null));
    }

    @Test
    void ignoresIdWhenMappingTrainingToEntity() {
        final var training = new Training();
        training.setId(UUID.randomUUID());
        final var entity = mapper.toTrainingEntity(training);

        assertNull(entity.getId());
    }

    @Test
    void createsTraineeAndTrainerEntitiesWhenMappingTraining() {
        final var traineeId = UUID.randomUUID();
        final var trainerId = UUID.randomUUID();
        final var training = new Training();
        training.setTraineeId(traineeId);
        training.setTrainerId(trainerId);
        final var entity = mapper.toTrainingEntity(training);

        assertNotNull(entity.getTrainee());
        assertEquals(traineeId, entity.getTrainee().getId());
        assertNotNull(entity.getTrainer());
        assertEquals(trainerId, entity.getTrainer().getId());
    }

    @Test
    void mapsNullFieldsCorrectly() {
        final var trainee = new TraineeEntity();
        final var trainer = new TrainerEntity();
        final var entity = new TrainingEntity();
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);
        final var training = mapper.toTraining(entity);

        assertNull(training.getId());
        assertNull(training.getTraineeId());
        assertNull(training.getTrainerId());
        assertNull(training.getTrainingName());
        assertNull(training.getTrainingType());
        assertNull(training.getTrainingDate());
        assertEquals(0, training.getDuration());
    }

    @Test
    void mapsNullTrainingTypeCorrectly() {
        final var entity = new TrainingEntity();
        final var training = mapper.toTraining(entity);

        assertNull(training.getTrainingType());
    }

}
