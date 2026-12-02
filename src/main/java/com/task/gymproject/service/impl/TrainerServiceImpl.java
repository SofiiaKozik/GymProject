package com.task.gymproject.service.impl;

import com.task.gymproject.dto.Trainer;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.exeption.EntityNotFoundExeption;
import com.task.gymproject.mapper.TrainerMapper;
import com.task.gymproject.mapper.TrainingTypeMapper;
import com.task.gymproject.mapper.UserMapper;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.service.api.TrainerService;
import com.task.gymproject.service.api.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Service
@Validated
@AllArgsConstructor
public class TrainerServiceImpl implements TrainerService {

    private final UserMapper userMapper;
    private final UserService userService;
    private final TrainingTypeMapper trainingTypeMapper;
    private final TrainerMapper trainerMapper;
    private final TrainerRepository trainerRepository;

    @Override
    @Transactional
    public Trainer createTrainer(final String firstName,
                                 final String lastName,
                                 final TrainingType specialization) {
        log.info("Creating trainer: FirstName ={}, LastName={}", firstName, lastName);
        final var userEntity = userService.initializeUser(firstName,lastName);
        final var trainerEntity = new TrainerEntity();
        trainerEntity.setTrainingType(trainingTypeMapper.toEntity(specialization));
        trainerEntity.setUser(userEntity);
        final var savedEntity = trainerRepository.save(trainerEntity);
        log.info("Trainer successfully created");

        return trainerMapper.toTrainer(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer getTrainerByUserName(final String userName) {
        log.info("Searching for trainer with UserName: {}", userName);
        return trainerMapper.toTrainer(getTrainerEntityByUsername(userName));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Trainer updateTrainer(final Trainer trainer) {
        log.info("Updating trainer with ID: {}", trainer.getId());

        if (trainer.getId() == null) {
            throw new IllegalArgumentException("Trainer ID cannot be null for update.");
        }

        final var trainerEntity = trainerMapper.toTrainerEntity(trainer);
        final var userEntity = userService.updateUser(userMapper.toUser(trainerEntity.getUser()));
        trainerEntity.setUser(userEntity);
        final var updatedTrainer = trainerRepository.save(trainerEntity);
        log.info("Trainer successfully updated");

        return trainerMapper.toTrainer(updatedTrainer);
    }

    @Override
    public TrainerEntity getTrainerEntityByUsername(final String userName) {
        return trainerRepository.findByUserUsername(userName)
                .orElseThrow(() -> {
                    log.warn("Trainer with UserName {} was not found", userName);
                    throw new EntityNotFoundExeption("Trainer with UserName " + userName + " was not found");
                });
    }
}
