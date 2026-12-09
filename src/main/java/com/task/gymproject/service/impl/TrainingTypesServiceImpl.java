package com.task.gymproject.service.impl;

import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainingTypesEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.mapper.TrainingTypeMapper;
import com.task.gymproject.repository.jpa.TrainingTypesRepository;
import com.task.gymproject.response.GetTrainingsTypeListResponse;
import com.task.gymproject.service.api.TrainingTypesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrainingTypesServiceImpl implements TrainingTypesService {

    private final TrainingTypesRepository trainingTypesRepository;
    private final TrainingTypeMapper trainingTypeMapper;

    @Override
    public TrainingTypesEntity getTrainingType(final TrainingType trainingType) {
        return trainingTypesRepository.findByTrainingTypeName(trainingType.name())
                .orElseThrow(() -> new EntityNotFoundException("Training type not found: " + trainingType));
    }

    @Override
    public List<TrainingTypesEntity> getAllTrainingTypes() {
        return trainingTypesRepository.findAll();
    }

    @Override
    public GetTrainingsTypeListResponse getAllTrainingTypesResponse() {
        final var trainingTypes = trainingTypeMapper.toProfileResponseList(trainingTypesRepository.findAll());

        return new GetTrainingsTypeListResponse(trainingTypes);
    }
}
