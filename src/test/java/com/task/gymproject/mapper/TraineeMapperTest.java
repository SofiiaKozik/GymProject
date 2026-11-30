package com.task.gymproject.mapper;

import com.task.gymproject.dto.Trainee;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TraineeMapperTest {

    private final TraineeMapper mapper = Mappers.getMapper(TraineeMapper.class);

    @Test
    void mapsEntityToTrainee() {
        final var traineeId = UUID.randomUUID();
        final var user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setFirstName("Jane");
        user.setLastName("Doe");
        user.setUsername("jane.doe");
        user.setPassword("password");
        user.setIsActive(true);
        final var entity = new TraineeEntity();
        entity.setId(traineeId);
        entity.setUser(user);
        entity.setDateOfBirth(LocalDate.of(1990, 1, 2));
        entity.setAddress("Main Street");
        final var trainee = mapper.toTrainee(entity);

        assertEquals(traineeId, trainee.getId());
        assertEquals("Jane", trainee.getFirstName());
        assertEquals("Doe", trainee.getLastName());
        assertEquals("jane.doe", trainee.getUsername());
        assertEquals("password", trainee.getPassword());
        assertTrue(trainee.getActive());
        assertEquals(entity.getDateOfBirth(), trainee.getDateOfBirth());
        assertEquals("Main Street", trainee.getAddress());
    }

    @Test
    void mapsTraineeToNewEntity() {
        final var trainee = new Trainee();
        trainee.setId(UUID.randomUUID());
        trainee.setFirstName("Jane");
        trainee.setLastName("Doe");
        trainee.setUsername("jane.doe");
        trainee.setPassword("password");
        trainee.setActive(true);
        trainee.setDateOfBirth(LocalDate.of(1990, 1, 2));
        trainee.setAddress("Main Street");
        final var entity = mapper.toTraineeEntity(trainee);

        assertNull(entity.getId());
        assertNotNull(entity.getUser());
        assertNull(entity.getUser().getId());
        assertEquals("Jane", entity.getUser().getFirstName());
        assertEquals("Doe", entity.getUser().getLastName());
        assertEquals("jane.doe", entity.getUser().getUsername());
        assertEquals("password", entity.getUser().getPassword());
        assertTrue(entity.getUser().getIsActive());
        assertEquals(trainee.getDateOfBirth(), entity.getDateOfBirth());
        assertEquals("Main Street", entity.getAddress());
    }

    @Test
    void mapsNullInputsToNull() {
        assertNull(mapper.toTrainee(null));
        assertNull(mapper.toTraineeEntity(null));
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
        assertNull(trainee.getDateOfBirth());
        assertNull(trainee.getAddress());
    }
}
