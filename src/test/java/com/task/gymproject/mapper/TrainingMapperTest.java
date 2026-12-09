
package com.task.gymproject.mapper;

import com.task.gymproject.dto.Training;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.*;
import com.task.gymproject.request.AddTrainingRequest;
import com.task.gymproject.request.GetTraineeTrainingListRequest;
import com.task.gymproject.request.GetTrainerTrainingListRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TrainingMapperTest {

    private final TrainingMapper mapper = new TrainingMapperImpl(new TrainingTypeMapperImpl());

    @Test
    void mapsEntityToTraining() {
        final var trainingId = UUID.randomUUID();
        final var traineeUsername = "john.doe";
        final var trainerUsername = "jane.smith";
        final var traineeUser = new UserEntity();
        traineeUser.setUsername(traineeUsername);
        final var trainerUser = new UserEntity();
        trainerUser.setUsername(trainerUsername);
        final var trainee = new TraineeEntity();
        trainee.setUser(traineeUser);
        final var trainer = new TrainerEntity();
        trainer.setUser(trainerUser);
        final var entity = new TrainingEntity();
        entity.setId(trainingId);
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);
        entity.setTrainingName("Morning workout");
        entity.setTrainingDate(LocalDate.of(2026, 11, 24));
        entity.setTrainingDuration(60);
        final var training = mapper.toTraining(entity);

        assertEquals(trainingId, training.getId());
        assertEquals(traineeUsername, training.getTraineeUsername());
        assertEquals(trainerUsername, training.getTrainerUsername());
        assertEquals("Morning workout", training.getTrainingName());
        assertEquals(entity.getTrainingDate(), training.getTrainingDate());
        assertEquals(60, training.getDuration());
    }

    @Test
    void mapsTrainingToNewEntity() {
        final var training = new Training();
        training.setId(UUID.randomUUID());
        training.setTraineeUsername("john.doe");
        training.setTrainerUsername("jane.smith");
        training.setTrainingName("Evening yoga");
        training.setTrainingDate(LocalDate.of(2026, 11, 24));
        training.setDuration(45);
        final var entity = mapper.toTrainingEntity(training);

        assertNotNull(entity);
        assertNull(entity.getId());
        assertNull(entity.getTrainee());
        assertNull(entity.getTrainer());
        assertNull(entity.getTrainingType());
        assertEquals("Evening yoga", entity.getTrainingName());
        assertEquals(training.getTrainingDate(), entity.getTrainingDate());
        assertEquals(45, entity.getTrainingDuration());
    }

    @Test
    void mapsNullInputsToNull() {
        assertNull(mapper.toTraining((TrainingEntity) null));
        assertNull(mapper.toTrainingEntity(null));
        assertNull(mapper.toTraineeTrainingCriteria(null));
        assertNull(mapper.toTrainerTrainingCriteria(null));
        assertNull(mapper.toTrainingProfileResponseTrainee(null));
        assertNull(mapper.toTrainingProfileResponseTrainer(null));
        assertNull(mapper.toTraining((AddTrainingRequest) null));
    }

    @Test
    void ignoresIdWhenMappingTrainingToEntity() {
        final var training = new Training();
        training.setId(UUID.randomUUID());
        final var entity = mapper.toTrainingEntity(training);

        assertNull(entity.getId());
    }

    @Test
    void ignoresTraineeTrainerAndTrainingTypeWhenMappingTrainingToEntity() {
        final var training = new Training();
        training.setTraineeUsername("john.doe");
        training.setTrainerUsername("jane.smith");
        final var entity = mapper.toTrainingEntity(training);

        assertNull(entity.getTrainee());
        assertNull(entity.getTrainer());
        assertNull(entity.getTrainingType());
    }

    @Test
    void mapsNullFieldsCorrectly() {
        final var entity = new TrainingEntity();
        final var training = mapper.toTraining(entity);

        assertNull(training.getId());
        assertNull(training.getTraineeUsername());
        assertNull(training.getTrainerUsername());
        assertNull(training.getTrainingName());
        assertNull(training.getTrainingDate());
        assertEquals(0, training.getDuration());
    }

    @Test
    void mapsTraineeTrainingListRequestToCriteria() {
        final var request = new GetTraineeTrainingListRequest();
        final var criteria = mapper.toTraineeTrainingCriteria(request);

        assertNotNull(criteria);
    }

    @Test
    void mapsTrainerTrainingListRequestToCriteria() {
        final var request = new GetTrainerTrainingListRequest();
        final var criteria = mapper.toTrainerTrainingCriteria(request);

        assertNotNull(criteria);
    }

    @Test
    void mapsTrainingEntityToTraineeProfileResponse() {
        final var trainerUser = new UserEntity();
        trainerUser.setUsername("jane.smith");
        final var trainingType = new TrainingTypesEntity();
        trainingType.setTrainingTypeName("YOGA");
        final var trainer = new TrainerEntity();
        trainer.setUser(trainerUser);
        trainer.setTrainingType(trainingType);
        final var entity = new TrainingEntity();
        entity.setTrainer(trainer);
        entity.setTrainingName("Morning yoga");
        entity.setTrainingDate(LocalDate.of(2026, 11, 24));
        entity.setTrainingDuration(45);
        final var response = mapper.toTrainingProfileResponseTrainee(entity);

        assertNotNull(response);
        assertEquals(TrainingType.YOGA, response.getTrainingType());
        assertEquals("jane.smith", response.getTrainerName());
        assertEquals("Morning yoga", response.getTrainingName());
        assertEquals(entity.getTrainingDate(), response.getTrainingDate());
        assertEquals(45, response.getTrainingDuration());
    }

    @Test
    void mapsTrainingEntityToTrainerProfileResponse() {
        final var traineeUser = new UserEntity();
        traineeUser.setUsername("john.doe");
        final var trainerUser = new UserEntity();
        trainerUser.setUsername("jane.smith");
        final var trainingType = new TrainingTypesEntity();
        trainingType.setTrainingTypeName("FITNESS");
        final var trainee = new TraineeEntity();
        trainee.setUser(traineeUser);
        final var trainer = new TrainerEntity();
        trainer.setUser(trainerUser);
        trainer.setTrainingType(trainingType);
        final var entity = new TrainingEntity();
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);
        entity.setTrainingName("Morning workout");
        entity.setTrainingDate(LocalDate.of(2026, 11, 24));
        entity.setTrainingDuration(60);
        final var response = mapper.toTrainingProfileResponseTrainer(entity);

        assertNotNull(response);
        assertEquals(TrainingType.FITNESS, response.getTrainingType());
        assertEquals("john.doe", response.getTraineeName());
        assertEquals("Morning workout", response.getTrainingName());
        assertEquals(entity.getTrainingDate(), response.getTrainingDate());
        assertEquals(60, response.getTrainingDuration());
    }

    @Test
    void mapsAddTrainingRequestToTraining() {
        final var request = new AddTrainingRequest();
        request.setTraineeUsername("john.doe");
        request.setTrainerUsername("jane.smith");
        request.setTrainingName("Morning workout");
        request.setTrainingDate(LocalDate.of(2026, 11, 24));
        request.setTrainingDuration(60);
        final var training = mapper.toTraining(request);

        assertNotNull(training);
        assertNull(training.getId());
        assertEquals("john.doe", training.getTraineeUsername());
        assertEquals("jane.smith", training.getTrainerUsername());
        assertEquals("Morning workout", training.getTrainingName());
        assertEquals(request.getTrainingDate(), training.getTrainingDate());
        assertEquals(60, training.getDuration());
    }
}
