package com.task.gymproject.mapper;

import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainingTypesEntity;
import com.task.gymproject.response.TrainingTypeProfileResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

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

    @Mapping(target = "trainingType", source = "trainingTypeName")
    @Mapping(target = "trainingTypeId", source = "id")
    TrainingTypeProfileResponse toProfileResponse(final TrainingTypesEntity entity);

    List<TrainingTypeProfileResponse> toProfileResponseList(final List<TrainingTypesEntity> entities);

    default TrainingType mapStringToEnum(final String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return TrainingType.valueOf(value.trim().toUpperCase());
    }
}
