package com.task.gymproject.service.impl;

import com.task.gymproject.dto.Trainee;
import com.task.gymproject.dto.Trainer;
import com.task.gymproject.entity.Role;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.mapper.TraineeMapper;
import com.task.gymproject.mapper.TrainerMapper;
import com.task.gymproject.repository.jpa.TraineeRepository;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.request.UpdateTraineeProfileRequest;
import com.task.gymproject.response.*;
import com.task.gymproject.service.api.TraineeService;
import com.task.gymproject.service.api.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Validated
@AllArgsConstructor
public class TraineeServiceImpl implements TraineeService {

    private final UserService userService;
    private  final TraineeRepository traineeRepository;
    private final TraineeMapper traineeMapper;
    private final TrainerRepository trainerRepository;
    private final TrainerMapper trainerMapper;


    @Override
    @Transactional
    public Trainee createTrainee(final String firstName,
                                 final String lastName,
                                 final LocalDate dateOfBirth,
                                 final String address) {
        log.info("Creating trainee: FirstName ={}, LastName={}", firstName, lastName);
        final var initializedUser = userService.initializeUser(firstName, lastName, Role.TRAINEE);
        final var traineeEntity = new TraineeEntity();
        traineeEntity.setDateOfBirth(dateOfBirth);
        traineeEntity.setAddress(address);
        traineeEntity.setUser(initializedUser.userEntity());
        final var savedEntity = traineeRepository.save(traineeEntity);
        log.info("Trainee successfully created");
        final var trainee = traineeMapper.toTrainee(savedEntity);
        trainee.setPassword(initializedUser.rawPassword());

        return trainee;
    }

    @Override
    public Trainee getTraineeByUserName(final String userName) {
        log.info("Searching for trainee with UserName: {}", userName);

        return traineeMapper.toTrainee(getTraineeEntityByUsername(userName));
    }

    @Override
    public TraineeEntity getTraineeEntityByUsername(final String userName) {
        return traineeRepository.findByUserUsername(userName)
                .orElseThrow(() -> {
                    log.warn("Trainee with UserName {} was not found", userName);
                    throw new EntityNotFoundException("Trainee with UserName " + userName + " was not found");
                });
    }

    @Override
    public Trainee updateTrainee(final Trainee trainee) {
        log.info("Updating trainee with ID: {}", trainee.getId());
        if (trainee.getId() == null) {
            throw new IllegalArgumentException("Trainee ID cannot be null for update.");
        }
        final var traineeEntity = getTraineeEntityByUsername(trainee.getUsername());
        final var user = traineeEntity.getUser();
        user.setFirstName(trainee.getFirstName());
        user.setLastName(trainee.getLastName());
        user.setIsActive(trainee.getActive());
        traineeEntity.setDateOfBirth(trainee.getDateOfBirth());
        traineeEntity.setAddress(trainee.getAddress());
        traineeEntity.setUser(user);
        final var updatedTrainee = traineeRepository.save(traineeEntity);
        log.info("Trainee successfully updated");

        return traineeMapper.toTrainee(updatedTrainee);
    }

    @Override
    @Transactional
    public void deleteTrainee(final String userName) {
        final var trainee = getTraineeEntityByUsername(userName);
        traineeRepository.delete(trainee);
        log.info("Trainee successfully deleted");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> getNotAssignedTrainers(final String traineeUsername) {
        log.info("Getting not assigned trainers for trainee: {}", traineeUsername);
        getTraineeEntityByUsername(traineeUsername);
        final var result = trainerRepository
                .findNotAssignedTrainers(traineeUsername)
                .stream()
                .map(trainerMapper::toTrainer)
                .toList();
        log.info("Found {} not assigned trainers for trainee: {}", result.size(), traineeUsername);

        return result;
    }

    @Override
    public List<Trainer> updateTrainersList(String traineeUsername, List<String> trainersUsernames) {
        log.info("Updating trainers list for trainee: {}", traineeUsername);
        if (trainersUsernames == null) {
            throw new IllegalArgumentException("Trainers list cannot be null");
        }
        final var trainee = getTraineeEntityByUsername(traineeUsername);
        final var usernames = trainersUsernames.stream()
                .peek(username -> {
                    if (username == null || username.isBlank()) {
                        throw new IllegalArgumentException("Trainer username cannot be null or blank");
                    }
                })
                .collect(Collectors.toSet());

        List<TrainerEntity> trainerEntities = usernames.isEmpty()
                ? List.of() : trainerRepository.findByUserUsernameIn(usernames);

        if (trainerEntities.size() != usernames.size()) {
            throw new EntityNotFoundException("One or more trainers were not found");
        }

        trainee.setTrainers(new HashSet<>(trainerEntities));

        log.info("Trainers list successfully updated for trainee: {}", traineeUsername);

        return trainerEntities.stream()
                .map(trainerMapper::toTrainer)
                .toList();
    }

    @Override
    public List<TrainerProfileResponse> getTraineeTrainers(final String traineeUsername) {
        log.info("Getting trainers for trainee: {}", traineeUsername);

        return getTraineeEntityByUsername(traineeUsername)
                .getTrainers()
                .stream()
                .map(trainerMapper::toTrainerProfileResponse)
                .toList();
    }

    @Override
    public void addTrainer(final String traineeUsername, final TrainerEntity trainer) {
        log.info("Adding trainer to trainee: {}", traineeUsername);
        final var trainee = getTraineeEntityByUsername(traineeUsername);
        final var alreadyAssigned = trainee.getTrainers().stream()
                .anyMatch(existing -> existing.getId().equals(trainer.getId()));

        if (!alreadyAssigned) {
            trainee.getTrainers().add(trainer);
            log.info("Trainer successfully added to trainee: {}", traineeUsername);
        } else {
            log.info("Trainer is already assigned to trainee: {}", traineeUsername);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public GetTraineeProfileResponse getTraineeProfile(final String username) {
        final var trainee = getTraineeByUserName(username);
        final var trainers = getTraineeTrainers(username);

        return traineeMapper.toGetTraineeProfileResponse(trainee, trainers);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UpdateTraineeResponse updateTraineeProfile(final String username, final UpdateTraineeProfileRequest request) {
        final var oldTrainee = getTraineeByUserName(username);
        final var trainee = traineeMapper.toTrainee(request);
        trainee.setId(oldTrainee.getId());
        final var updatedTrainee = updateTrainee(trainee);
        final var trainers = getTraineeTrainers(username);

        return traineeMapper.toUpdateTraineeResponse(updatedTrainee, trainers);
    }

    @Override
    @Transactional(readOnly = true)
    public GetNotAssignedOnTraineeTrainersResponse getNotAssignedTrainersResponse(final String username) {
        final var trainers = getNotAssignedTrainers(username);
        final var trainerResponses = trainers.stream()
                .map(trainerMapper::toTrainerProfileResponse)
                .toList();

        return new GetNotAssignedOnTraineeTrainersResponse(trainerResponses);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UpdateTraineesTrainersListResponse updateTraineeTrainers(final String username,
                                                                    final List<String> trainersUsernames) {
        updateTrainersList(username, trainersUsernames);
        final var trainers = getTraineeTrainers(username);

        return new UpdateTraineesTrainersListResponse(trainers);
    }

}
