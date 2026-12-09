package com.task.gymproject.repository.jpa;

import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainingTypesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainingTypesRepository extends JpaRepository<TrainingTypesEntity, UUID> {

    Optional<TrainingTypesEntity> findByTrainingTypeName(String trainingType);

}
