package com.task.gymproject.mapper;

import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainingTypesEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TrainingTypeMapperTest {

    private final TrainingTypeMapper mapper = Mappers.getMapper(TrainingTypeMapper.class);

    @Test
    void mapsEnumToEntity() {
        final var type = TrainingType.FITNESS;
        final var result = mapper.toEntity(type);

        assertNotNull(result);
        assertNull(result.getId());
        assertEquals("FITNESS", result.getTrainingTypeName());
    }

    @Test
    void mapsEntityToEnum() {
        final var entity = new TrainingTypesEntity();
        entity.setId(UUID.randomUUID());
        entity.setTrainingTypeName("YOGA");
        final var result = mapper.toDto(entity);

        assertEquals(TrainingType.YOGA, result);
    }

    @Test
    void mapsNullEnumToNullEntity() {
        assertNull(mapper.toEntity(null));
    }

    @Test
    void mapsNullEntityToNullEnum() {
        assertNull(mapper.toDto(null));
    }

    @Test
    void mapsNullStringToNullEnum() {
        assertNull(mapper.mapStringToEnum(null));
    }

    @Test
    void mapsBlankStringToNullEnum() {
        assertNull(mapper.mapStringToEnum("   "));
    }

    @Test
    void mapsStringIgnoringCaseAndWhitespace() {
        final var result = mapper.mapStringToEnum("  stretching  ");

        assertEquals(TrainingType.STRETCHING, result);
    }

    @Test
    void mapsAllEnumValuesCorrectly() {
        for (TrainingType type : TrainingType.values()) {
            final var entity = mapper.toEntity(type);

            assertEquals(type.name(), entity.getTrainingTypeName());
            assertEquals(type, mapper.toDto(entity));
        }
    }

    @Test
    void throwsExceptionForInvalidTrainingType() {
        assertThrows(IllegalArgumentException.class, () -> mapper.mapStringToEnum("SWIMMING"));
    }

    @Test
    void mapsEntityToProfileResponse() {
        final var id = UUID.randomUUID();
        final var entity = new TrainingTypesEntity();
        entity.setId(id);
        entity.setTrainingTypeName("FITNESS");
        final var response = mapper.toProfileResponse(entity);

        assertNotNull(response);
        assertEquals(id, response.getTrainingTypeId());
        assertEquals("FITNESS", response.getTrainingType());
    }

    @Test
    void mapsNullEntityToNullProfileResponse() {
        assertNull(mapper.toProfileResponse(null));
    }

    @Test
    void mapsEntityListToProfileResponseList() {
        final var fitnessId = UUID.randomUUID();
        final var yogaId = UUID.randomUUID();
        final var fitness = new TrainingTypesEntity();
        fitness.setId(fitnessId);
        fitness.setTrainingTypeName("FITNESS");
        final var yoga = new TrainingTypesEntity();
        yoga.setId(yogaId);
        yoga.setTrainingTypeName("YOGA");
        final var entities = List.of(fitness, yoga);
        final var responses = mapper.toProfileResponseList(entities);

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(fitnessId, responses.get(0).getTrainingTypeId());
        assertEquals("FITNESS", responses.get(0).getTrainingType());
        assertEquals(yogaId, responses.get(1).getTrainingTypeId());
        assertEquals("YOGA", responses.get(1).getTrainingType());
    }

    @Test
    void mapsEmptyEntityListToEmptyResponseList() {
        final var responses = mapper.toProfileResponseList(List.of());

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void mapsNullEntityListToNullResponseList() {
        assertNull(mapper.toProfileResponseList(null));
    }
}
