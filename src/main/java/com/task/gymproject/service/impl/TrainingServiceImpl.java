package com.task.gymproject.service.impl;

import com.task.gymproject.dto.TraineeTrainingCriteria;
import com.task.gymproject.dto.TrainerTrainingCriteria;
import com.task.gymproject.dto.Training;
import com.task.gymproject.mapper.TrainingMapper;
import com.task.gymproject.repository.jpa.TrainingRepository;
import com.task.gymproject.service.api.TraineeService;
import com.task.gymproject.service.api.TrainerService;
import com.task.gymproject.service.api.TrainingService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Validated
@AllArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final TrainingMapper trainingMapper;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingRepository trainingRepository;

    @Override
    @Transactional
    public void createTraining(final Training training) {
        log.info("Creating training with ID: {}", training.getId());
        final var trainingEntity = trainingMapper.toTrainingEntity(training);
        final var trainee = traineeService.getTraineeEntityByUsername(trainingEntity.getTrainee().getUser().getUsername());
        final var trainer = trainerService.getTrainerEntityByUsername(trainingEntity.getTrainer().getUser().getUsername());
        trainingEntity.setTrainee(trainee);
        trainingEntity.setTrainer(trainer);
        trainee.getTrainers().add(trainer);
        trainingRepository.save(trainingEntity);

        log.info("Training successfully created");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainings(final String username,
                                              final TraineeTrainingCriteria criteria) {
        log.info("Getting trainings for trainee: {}", username);
        validateDateRange(criteria.getFromDate(), criteria.getToDate());
        final var trainings = trainingRepository.findTraineeTrainings(username,
                criteria.getFromDate(),
                criteria.getToDate(),
                normalize(criteria.getTrainerUsername()),
                normalize(criteria.getTrainingType() == null
                        ? null
                        : criteria.getTrainingType().toString()));
        log.info("Found {} trainings for trainee: {}", trainings.size(), username);

        return trainings.stream()
                .map(trainingMapper::toTraining)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainings(final String username,
                                              final TrainerTrainingCriteria criteria) {
        log.info("Getting trainings for trainer: {}", username);
        validateDateRange(criteria.getFromDate(), criteria.getToDate());
        final var trainings = trainingRepository.findTrainerTrainings(username,
                criteria.getFromDate(),
                criteria.getToDate(),
                normalize(criteria.getTraineeUsername()));
        log.info("Found {} trainings for trainer: {}", trainings.size(), username);

        return trainings.stream()
                .map(trainingMapper::toTraining)
                .toList();
    }

    private void validateDateRange(final LocalDate fromDate, final LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            log.info("From date {} is after to date {}", fromDate, toDate);
            throw new IllegalArgumentException("From date cannot be after to date");
        }
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

}
