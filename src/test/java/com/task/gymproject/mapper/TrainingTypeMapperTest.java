package com.task.gymproject.mapper;

import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainingTypesEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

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
        final var result = mapper.toEntity(null);

        assertNull(result);
    }

    @Test
    void mapsNullEntityToNullEnum() {
        final var result = mapper.toDto(null);

        assertNull(result);
    }

    @Test
    void mapsNullStringToNullEnum() {
        final var result = mapper.mapStringToEnum(null);

        assertNull(result);
    }

    @Test
    void mapsBlankStringToNullEnum() {
        final var result = mapper.mapStringToEnum("   ");

        assertNull(result);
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

}
