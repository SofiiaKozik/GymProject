package com.task.gymproject.service.impl;

import com.task.gymproject.dto.TraineeTrainingCriteria;
import com.task.gymproject.dto.TrainerTrainingCriteria;
import com.task.gymproject.dto.Training;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.mapper.TrainingMapper;
import com.task.gymproject.repository.jpa.TraineeRepository;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.repository.jpa.TrainingRepository;
import com.task.gymproject.request.GetTraineeTrainingListRequest;
import com.task.gymproject.request.GetTrainerTrainingListRequest;
import com.task.gymproject.response.GetTrainingListResponseTrainee;
import com.task.gymproject.response.GetTrainingListResponseTrainer;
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
import java.util.Locale;

@Slf4j
@Service
@Validated
@AllArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final TrainingMapper trainingMapper;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingRepository trainingRepository;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;

    @Override
    @Transactional
    public void createTraining(final Training training) {
        log.info("Creating training with ID: {}", training.getId());
        final var trainee = traineeService.getTraineeEntityByUsername(training.getTraineeUsername());
        final var trainer = trainerService.getTrainerEntityByUsername(training.getTrainerUsername());
        final var trainingEntity = trainingMapper.toTrainingEntity(training);
        trainingEntity.setTrainee(trainee);
        trainingEntity.setTrainer(trainer);
        trainingEntity.setTrainingType(trainer.getTrainingType());
        traineeService.addTrainer(trainee.getUser().getUsername(), trainer);
        trainingRepository.save(trainingEntity);
        log.info("Training successfully created");
    }

    @Override
    public List<Training> getTraineeTrainings(final String username, final TraineeTrainingCriteria criteria) {
        traineeRepository.findByUserUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee with username " + username + " was not found"));
        log.info("Getting trainings for trainee: {}", username);
        validateDateRange(criteria.getFromDate(), criteria.getToDate());
        final var trainings = trainingRepository.findTraineeTrainings(username,
                criteria.getFromDate(),
                criteria.getToDate(),
                normalize(criteria.getTrainerUsername()),
                normalize(criteria.getTrainingType() == null ? null : criteria.getTrainingType().toString()));
        log.info("Found {} trainings for trainee: {}", trainings.size(), username);

        return trainings.stream()
                .map(trainingMapper::toTraining)
                .toList();
    }

    @Override
    public List<Training> getTrainerTrainings(final String username,
                                              final TrainerTrainingCriteria criteria) {
        trainerRepository.findByUserUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainer with username " + username + " was not found"));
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

    @Override
    @Transactional(readOnly = true)
    public GetTrainingListResponseTrainee getTraineeTrainingList(final String username,
                                                                 final GetTraineeTrainingListRequest request) {
        final var criteria = trainingMapper.toTraineeTrainingCriteria(request);
        final var trainings = trainingRepository.findTraineeTrainings(
                username,
                criteria.getFromDate(),
                criteria.getToDate(),
                normalize(criteria.getTrainerUsername()),
                normalize(criteria.getTrainingType() == null
                        ? null
                        : criteria.getTrainingType().name()));
        final var trainingProfiles = trainings.stream()
                .map(trainingMapper::toTrainingProfileResponseTrainee)
                .toList();

        return new GetTrainingListResponseTrainee(trainingProfiles);
    }

    @Override
    @Transactional(readOnly = true)
    public GetTrainingListResponseTrainer getTrainerTrainingList(final String username, final GetTrainerTrainingListRequest request) {
        final var criteria = trainingMapper.toTrainerTrainingCriteria(request);
        final var trainings = trainingRepository.findTrainerTrainings(
                username,
                criteria.getFromDate(),
                criteria.getToDate(),
                normalize(criteria.getTraineeUsername()));
        final var trainingProfiles = trainings.stream()
                .map(trainingMapper::toTrainingProfileResponseTrainer)
                .toList();

        return new GetTrainingListResponseTrainer(trainingProfiles);
    }

    private void validateDateRange(final LocalDate fromDate, final LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            log.info("From date {} is after to date {}", fromDate, toDate);

            throw new IllegalArgumentException("From date cannot be after to date");
        }
    }

    private String normalize(final String value) {
        if (value == null || value.isBlank()) {
            return "";
        }

        return value.trim().toLowerCase(Locale.ROOT);
    }

}
