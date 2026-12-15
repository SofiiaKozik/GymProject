package com.task.gymproject.mapper;

import com.task.gymproject.dto.Trainer;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.entity.TrainingTypesEntity;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.request.UpdateTrainerProfileRequest;
import com.task.gymproject.response.TraineeProfileResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TrainerMapperTest {
    private final TrainerMapper mapper = Mappers.getMapper(TrainerMapper.class);

    @Test
    void mapsEntityToTrainer() {
        final var trainerId = UUID.randomUUID();
        final var user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setFirstName("John");
        user.setLastName("Smith");
        user.setUsername("john.smith");
        user.setPassword("password");
        user.setIsActive(true);
        final var trainingType = new TrainingTypesEntity();
        trainingType.setTrainingTypeName(TrainingType.YOGA.name());
        final var entity = new TrainerEntity();
        entity.setId(trainerId);
        entity.setUser(user);
        entity.setTrainingType(trainingType);
        final var trainer = mapper.toTrainer(entity);

        assertEquals(trainerId, trainer.getId());
        assertEquals("John", trainer.getFirstName());
        assertEquals("Smith", trainer.getLastName());
        assertEquals("john.smith", trainer.getUsername());
        assertEquals("password", trainer.getPassword());
        assertTrue(trainer.getActive());
        assertEquals(TrainingType.YOGA, trainer.getSpecialization());
    }

    @Test
    void mapsTrainerToNewEntity() {
        final var trainer = new Trainer();
        trainer.setId(UUID.randomUUID());
        trainer.setFirstName("John");
        trainer.setLastName("Smith");
        trainer.setUsername("john.smith");
        trainer.setPassword("password");
        trainer.setActive(true);
        trainer.setSpecialization(TrainingType.YOGA);
        final var entity = mapper.toTrainerEntity(trainer);

        assertNotNull(entity);
        assertNull(entity.getId());
        assertNotNull(entity.getUser());
        assertNull(entity.getUser().getId());
        assertEquals("John", entity.getUser().getFirstName());
        assertEquals("Smith", entity.getUser().getLastName());
        assertEquals("john.smith", entity.getUser().getUsername());
        assertEquals("password", entity.getUser().getPassword());
        assertTrue(entity.getUser().getIsActive());
        assertNull(entity.getTrainingType());
    }

    @Test
    void mapsNullInputsToNull() {
        assertNull(mapper.toTrainer((TrainerEntity) null));
        assertNull(mapper.toTrainerEntity(null));
        assertNull(mapper.toTrainerProfileResponse((TrainerEntity) null));
        assertNull(mapper.toTrainerProfileResponse((Trainer) null));
        assertNull(mapper.toTrainer((TrainerEntity) null));
    }

    @Test
    void mapsInactiveUserCorrectly() {
        final var user = new UserEntity();
        user.setIsActive(false);
        final var entity = new TrainerEntity();
        entity.setUser(user);
        final var trainer = mapper.toTrainer(entity);

        assertFalse(trainer.getActive());
    }

    @Test
    void mapsTrainerEntityToProfileResponse() {
        final var user = new UserEntity();
        user.setUsername("john.smith");
        user.setFirstName("John");
        user.setLastName("Smith");
        final var trainingType = new TrainingTypesEntity();
        trainingType.setTrainingTypeName("YOGA");
        final var entity = new TrainerEntity();
        entity.setUser(user);
        entity.setTrainingType(trainingType);
        final var response = mapper.toTrainerProfileResponse(entity);

        assertNotNull(response);
        assertEquals("john.smith", response.getUsername());
        assertEquals("John", response.getFirstName());
        assertEquals("Smith", response.getLastName());
        assertEquals(TrainingType.YOGA, response.getSpecialization());
    }

    @Test
    void mapsTrainerToProfileResponse() {
        final var trainer = new Trainer();
        trainer.setUsername("john.smith");
        trainer.setFirstName("John");
        trainer.setLastName("Smith");
        trainer.setSpecialization(TrainingType.YOGA);
        final var response = mapper.toTrainerProfileResponse(trainer);

        assertNotNull(response);
        assertEquals("john.smith", response.getUsername());
        assertEquals("John", response.getFirstName());
        assertEquals("Smith", response.getLastName());
        assertEquals(TrainingType.YOGA, response.getSpecialization());
    }

    @Test
    void mapsTrainerToGetProfileResponse() {
        final var trainer = new Trainer();
        trainer.setUsername("john.smith");
        trainer.setFirstName("John");
        trainer.setLastName("Smith");
        trainer.setSpecialization(TrainingType.YOGA);
        final var trainees = List.<TraineeProfileResponse>of();
        final var response = mapper.toGetTrainerProfileResponse(trainer, trainees);

        assertNotNull(response);
        assertNotNull(response.getTrainees());
        assertTrue(response.getTrainees().isEmpty());
    }

    @Test
    void mapsUpdateRequestToTrainer() {
        final var request = new UpdateTrainerProfileRequest();
        request.setFirstName("John");
        request.setLastName("Smith");
        request.setIsActive(true);
        final var trainer = mapper.toTrainer(request);

        assertNotNull(trainer);
        assertNull(trainer.getId());
        assertEquals("John", trainer.getFirstName());
        assertEquals("Smith", trainer.getLastName());
        assertTrue(trainer.getActive());
        assertNull(trainer.getPassword());
    }

    @Test
    void mapsTrainerToUpdateResponse() {
        final var trainer = new Trainer();
        trainer.setUsername("john.smith");
        final var trainees = List.<TraineeProfileResponse>of();
        final var response = mapper.toUpdateTrainerResponse(trainer, trainees);

        assertNotNull(response);
        assertEquals("john.smith", response.getUsername());
        assertNotNull(response.getTrainees());
        assertTrue(response.getTrainees().isEmpty());
    }
}
