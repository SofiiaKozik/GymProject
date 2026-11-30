package com.task.gymproject.mapper;

import com.task.gymproject.dto.Trainer;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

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
        final var entity = new TrainerEntity();
        entity.setId(trainerId);
        entity.setUser(user);
        final var trainer = mapper.toTrainer(entity);

        assertEquals(trainerId, trainer.getId());
        assertEquals("John", trainer.getFirstName());
        assertEquals("Smith", trainer.getLastName());
        assertEquals("john.smith", trainer.getUsername());
        assertEquals("password", trainer.getPassword());
        assertTrue(trainer.getActive());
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
        final var entity = mapper.toTrainerEntity(trainer);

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
        assertNull(mapper.toTrainer(null));
        assertNull(mapper.toTrainerEntity(null));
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
    void ignoresIdsWhenMappingTrainerToEntity() {
        final var trainer = new Trainer();
        trainer.setId(UUID.randomUUID());
        final var entity = mapper.toTrainerEntity(trainer);

        assertNull(entity.getId());
        assertNull(entity.getUser().getId());
    }

    @Test
    void createsUserEntityWhenMappingEmptyTrainer() {
        final var trainer = new Trainer();
        final var entity = mapper.toTrainerEntity(trainer);

        assertNotNull(entity);
        assertNotNull(entity.getUser());
    }

    @Test
    void mapsNullFieldsCorrectly() {
        final var user = new UserEntity();
        final var entity = new TrainerEntity();
        entity.setUser(user);
        final var trainer = mapper.toTrainer(entity);

        assertNull(trainer.getFirstName());
        assertNull(trainer.getLastName());
        assertNull(trainer.getUsername());
        assertNull(trainer.getPassword());
    }
}
