package com.task.gymproject.service.impl;

import com.task.gymproject.dto.Trainee;
import com.task.gymproject.dto.Trainer;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.mapper.TraineeMapper;
import com.task.gymproject.mapper.TrainerMapper;
import com.task.gymproject.mapper.UserMapper;
import com.task.gymproject.repository.jpa.TraineeRepository;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.service.api.TraineeService;
import com.task.gymproject.service.api.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    private final UserMapper userMapper;
    private final TrainerRepository trainerRepository;
    private final TrainerMapper trainerMapper;


    @Override
    @Transactional
    public Trainee createTrainee(final String firstName,
                                 final String lastName,
                                 final LocalDate dateOfBirth,
                                 final String address) {
        log.info("Creating trainee: FirstName ={}, LastName={}", firstName, lastName);
        final var userEntity = userService.initializeUser(firstName,lastName);
        final var traineeEntity = new TraineeEntity();
        traineeEntity.setDateOfBirth(dateOfBirth);
        traineeEntity.setAddress(address);
        traineeEntity.setUser(userEntity);
        final var savedEntity = traineeRepository.save(traineeEntity);
        log.info("Trainee successfully created");

        return traineeMapper.toTrainee(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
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
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Trainee updateTrainee(final Trainee trainee) {
        log.info("Updating trainee with ID: {}", trainee.getId());
        if (trainee.getId() == null) {
            throw new IllegalArgumentException("Trainee ID cannot be null for update.");
        }
        final var traineeEntity = traineeMapper.toTraineeEntity(trainee);
        final var userEntity = userService.updateUser(userMapper.toUser(traineeEntity.getUser()));
        traineeEntity.setUser(userEntity);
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
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<Trainer> updateTrainersList(String traineeUsername, List<Trainer> trainers){
        log.info("Updating trainers list for trainee: {}", traineeUsername);
        if (trainers == null) {
            throw new IllegalArgumentException("Trainers list cannot be null");
        }
        final var trainee = getTraineeEntityByUsername(traineeUsername);
        final var usernames = trainers.stream()
                .map(trainer -> {
                    if (trainer == null || trainer.getUsername() == null || trainer.getUsername().isBlank()) {
                        throw new IllegalArgumentException("Trainer username cannot be null or blank");
                    }
                    return trainer.getUsername();
                })
                .collect(Collectors.toSet());

        if (usernames.contains(traineeUsername)) {
            throw new IllegalArgumentException("Trainee cannot assign themselves as a trainer");
        }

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
}
