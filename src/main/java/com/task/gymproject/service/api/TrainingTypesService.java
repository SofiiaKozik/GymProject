package com.task.gymproject.service.api;

import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainingTypesEntity;
import com.task.gymproject.response.GetTrainingsTypeListResponse;

import java.util.List;

public interface TrainingTypesService {

    TrainingTypesEntity getTrainingType(final TrainingType trainingType);

    List<TrainingTypesEntity> getAllTrainingTypes();

    GetTrainingsTypeListResponse getAllTrainingTypesResponse();
}
