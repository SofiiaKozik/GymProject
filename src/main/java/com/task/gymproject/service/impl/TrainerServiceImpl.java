package com.task.gymproject.service.impl;

import com.task.gymproject.dto.Trainer;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.Role;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.mapper.TraineeMapper;
import com.task.gymproject.mapper.TrainerMapper;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.request.UpdateTrainerProfileRequest;
import com.task.gymproject.response.GetTrainerProfileResponse;
import com.task.gymproject.response.TraineeProfileResponse;
import com.task.gymproject.response.UpdateTrainerResponse;
import com.task.gymproject.service.api.TrainerService;
import com.task.gymproject.service.api.TrainingTypesService;
import com.task.gymproject.service.api.UserService;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Slf4j
@Service
@Validated
@AllArgsConstructor
public class TrainerServiceImpl implements TrainerService {

    private final UserService userService;
    private final TrainerMapper trainerMapper;
    private final TrainerRepository trainerRepository;
    private final TrainingTypesService trainingTypesService;
    private final TraineeMapper traineeMapper;

    @Override
    @Transactional
    public Trainer createTrainer(final String firstName,
                                 final String lastName,
                                 final TrainingType specialization) {
        log.info("Creating trainer: FirstName ={}, LastName={}", firstName, lastName);
        final var initializedUser = userService.initializeUser(firstName, lastName, Role.TRAINER);
        final var trainerEntity = new TrainerEntity();
        trainerEntity.setTrainingType(trainingTypesService.getTrainingType(specialization));
        trainerEntity.setUser(initializedUser.userEntity());
        final var savedEntity = trainerRepository.save(trainerEntity);
        log.info("Trainer successfully created");
        final var trainer = trainerMapper.toTrainer(savedEntity);
        trainer.setPassword(initializedUser.rawPassword());

        return trainer;
    }

    @Override
    public Trainer getTrainerByUserName(final String userName) {
        log.info("Searching for trainer with UserName: {}", userName);
        return trainerMapper.toTrainer(getTrainerEntityByUsername(userName));
    }

    @Override
    public Trainer updateTrainer(final Trainer trainer) {
        log.info("Updating trainer with ID: {}", trainer.getId());
        if (trainer.getId() == null) {
            throw new IllegalArgumentException("Trainer ID cannot be null for update.");
        }
        final var trainerEntity = getTrainerEntityByUsername(trainer.getUsername());
        final var user = trainerEntity.getUser();
        user.setFirstName(trainer.getFirstName());
        user.setLastName(trainer.getLastName());
        user.setIsActive(trainer.getActive());
        trainerEntity.setUser(user);
        final var trainingType = trainingTypesService.getTrainingType(trainer.getSpecialization());
        trainerEntity.setTrainingType(trainingType);
        final var updatedTrainer = trainerRepository.save(trainerEntity);
        log.info("Trainer successfully updated");

        return trainerMapper.toTrainer(updatedTrainer);
    }

    @Override
    public TrainerEntity getTrainerEntityByUsername(final String userName) {
        return trainerRepository.findByUserUsername(userName)
                .orElseThrow(() -> {
                    log.warn("Trainer with UserName {} was not found", userName);
                    throw new EntityNotFoundException("Trainer with UserName " + userName + " was not found");
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<TraineeProfileResponse> getTrainerTrainees(final String trainerUsername) {
        log.info("Getting trainees for trainer: {}", trainerUsername);

        return getTrainerEntityByUsername(trainerUsername)
                .getTrainees()
                .stream()
                .map(traineeMapper::toTraineeProfileResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GetTrainerProfileResponse getTrainerProfile(final String username) {
        final var trainer = getTrainerByUserName(username);
        final var trainees = getTrainerTrainees(username);

        return trainerMapper.toGetTrainerProfileResponse(trainer, trainees);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UpdateTrainerResponse updateTrainerProfile(final String username, final UpdateTrainerProfileRequest request) {
        final var oldTrainer = getTrainerByUserName(username);
        final var trainer = trainerMapper.toTrainer(request);
        trainer.setId(oldTrainer.getId());
        final var updatedTrainer = updateTrainer(trainer);
        final var trainees = getTrainerTrainees(username);

        return trainerMapper.toUpdateTrainerResponse(updatedTrainer, trainees);
    }
}
