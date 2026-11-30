package com.task.gymproject.mapper;

import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainingTypesEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TrainingTypeMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(source = "type", target = "trainingTypeName", qualifiedByName = "enumToString")
    TrainingTypesEntity toEntity(final TrainingType type);

    default TrainingType toDto(final TrainingTypesEntity entity) {
        return entity == null ? null : mapStringToEnum(entity.getTrainingTypeName());
    }

    @Named("enumToString")
    default String enumToString(final TrainingType type) {
        return type != null ? type.name() : null;
    }

    default TrainingType mapStringToEnum(final String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return TrainingType.valueOf(value.trim().toUpperCase());
    }
}
