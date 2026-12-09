package com.task.gymproject.mapper;

import com.task.gymproject.dto.Trainee;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.request.UpdateTraineeProfileRequest;
import com.task.gymproject.response.TrainerProfileResponse;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TraineeMapperTest {

    private final TraineeMapper mapper = Mappers.getMapper(TraineeMapper.class);

    @Test
    void mapsEntityToTrainee() {
        final var traineeId = UUID.randomUUID();
        final var user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setFirstName("John");
        user.setLastName("Smith");
        user.setUsername("john.smith");
        user.setPassword("password");
        user.setIsActive(true);
        final var entity = new TraineeEntity();
        entity.setId(traineeId);
        entity.setUser(user);
        final var trainee = mapper.toTrainee(entity);

        assertEquals(traineeId, trainee.getId());
        assertEquals("John", trainee.getFirstName());
        assertEquals("Smith", trainee.getLastName());
        assertEquals("john.smith", trainee.getUsername());
        assertEquals("password", trainee.getPassword());
        assertTrue(trainee.getActive());
    }

    @Test
    void mapsTraineeToNewEntity() {
        final var trainee = new Trainee();
        trainee.setId(UUID.randomUUID());
        trainee.setFirstName("John");
        trainee.setLastName("Smith");
        trainee.setUsername("john.smith");
        trainee.setPassword("password");
        trainee.setActive(true);
        final var entity = mapper.toTraineeEntity(trainee);

        assertNotNull(entity);
        assertNull(entity.getId());
        assertNotNull(entity.getUser());
        assertNull(entity.getUser().getId());
        assertEquals("John", entity.getUser().getFirstName());
        assertEquals("Smith", entity.getUser().getLastName());
        assertEquals("john.smith", entity.getUser().getUsername());
        assertEquals("password", entity.getUser().getPassword());
        assertTrue(entity.getUser().getIsActive());
    }

    @Test
    void mapsNullInputsToNull() {
        assertNull(mapper.toTrainee((TraineeEntity) null));
        assertNull(mapper.toTraineeEntity(null));
        assertNull(mapper.toTraineeProfileResponse(null));
    }

    @Test
    void mapsInactiveUserCorrectly() {
        final var user = new UserEntity();
        user.setIsActive(false);
        final var entity = new TraineeEntity();
        entity.setUser(user);
        final var trainee = mapper.toTrainee(entity);

        assertFalse(trainee.getActive());
    }

    @Test
    void ignoresIdsWhenMappingTraineeToEntity() {
        final var trainee = new Trainee();
        trainee.setId(UUID.randomUUID());
        final var entity = mapper.toTraineeEntity(trainee);

        assertNull(entity.getId());
        assertNull(entity.getUser().getId());
    }

    @Test
    void createsUserEntityWhenMappingEmptyTrainee() {
        final var trainee = new Trainee();
        final var entity = mapper.toTraineeEntity(trainee);

        assertNotNull(entity);
        assertNotNull(entity.getUser());
    }

    @Test
    void mapsNullFieldsCorrectly() {
        final var user = new UserEntity();
        final var entity = new TraineeEntity();
        entity.setUser(user);
        final var trainee = mapper.toTrainee(entity);

        assertNull(trainee.getFirstName());
        assertNull(trainee.getLastName());
        assertNull(trainee.getUsername());
        assertNull(trainee.getPassword());
    }

    @Test
    void mapsTraineeEntityToProfileResponse() {
        final var user = new UserEntity();
        user.setUsername("john.smith");
        user.setFirstName("John");
        user.setLastName("Smith");
        final var entity = new TraineeEntity();
        entity.setUser(user);
        final var response = mapper.toTraineeProfileResponse(entity);

        assertNotNull(response);
        assertEquals("john.smith", response.getUsername());
        assertEquals("John", response.getFirstName());
        assertEquals("Smith", response.getLastName());
    }

    @Test
    void mapsTraineeToGetProfileResponse() {
        final var trainee = new Trainee();
        trainee.setUsername("john.smith");
        trainee.setFirstName("John");
        trainee.setLastName("Smith");
        final var trainers = List.<TrainerProfileResponse>of();
        final var response = mapper.toGetTraineeProfileResponse(trainee, trainers);

        assertNotNull(response);
        assertNotNull(response.getTrainers());
        assertTrue(response.getTrainers().isEmpty());
    }

    @Test
    void mapsUpdateRequestToTrainee() {
        final var request = new UpdateTraineeProfileRequest();
        request.setFirstName("John");
        request.setLastName("Smith");
        request.setIsActive(true);
        final var trainee = mapper.toTrainee(request);

        assertNotNull(trainee);
        assertNull(trainee.getId());
        assertEquals("John", trainee.getFirstName());
        assertEquals("Smith", trainee.getLastName());
        assertTrue(trainee.getActive());
        assertNull(trainee.getPassword());
    }

    @Test
    void mapsTraineeToUpdateResponse() {
        final var trainee = new Trainee();
        trainee.setUsername("john.smith");
        final var trainers = List.<TrainerProfileResponse>of();
        final var response = mapper.toUpdateTraineeResponse(trainee, trainers);

        assertNotNull(response);
        assertEquals("john.smith", response.getUserName());
        assertNotNull(response.getTrainers());
        assertTrue(response.getTrainers().isEmpty());
    }
}