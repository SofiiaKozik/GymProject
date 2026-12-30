package com.task.gymproject.service.impl;

import com.task.gymproject.dto.InitializedUser;
import com.task.gymproject.dto.Trainer;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.Role;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.entity.TrainingTypesEntity;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.mapper.TraineeMapper;
import com.task.gymproject.mapper.TrainerMapper;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.request.UpdateTrainerProfileRequest;
import com.task.gymproject.response.GetTrainerProfileResponse;
import com.task.gymproject.response.TraineeProfileResponse;
import com.task.gymproject.response.UpdateTrainerResponse;
import com.task.gymproject.service.api.TrainingTypesService;
import com.task.gymproject.service.api.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private TrainerMapper trainerMapper;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TraineeMapper traineeMapper;

    @Mock
    private TrainingTypesService trainingTypesService;

    @InjectMocks
    private TrainerServiceImpl trainerService;

    @Test
    void createTrainer_shouldReturnCreatedTrainer() {
        final var firstName = "John";
        final var lastName = "Doe";
        final var specialization = TrainingType.FITNESS;
        final var userEntity = new UserEntity();
        final var rawPassword = "rawPassword";
        final var initializedUser = new InitializedUser(userEntity, rawPassword);
        final var trainingTypeEntity = new TrainingTypesEntity();
        final var trainerEntity = new TrainerEntity();
        final var expected = new Trainer();
        when(userService.initializeUser(firstName, lastName, Role.TRAINER)).thenReturn(initializedUser);
        when(trainingTypesService.getTrainingType(specialization)).thenReturn(trainingTypeEntity);
        when(trainerRepository.save(any(TrainerEntity.class))).thenReturn(trainerEntity);
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(expected);
        final var result = trainerService.createTrainer(firstName, lastName, specialization);

        assertEquals(expected, result);
        assertEquals(rawPassword, result.getPassword());
        verify(userService).initializeUser(firstName, lastName, Role.TRAINER);
        verify(trainingTypesService).getTrainingType(specialization);
        verify(trainerRepository).save(any(TrainerEntity.class));
        verify(trainerMapper).toTrainer(trainerEntity);
    }

    @Test
    void getTrainerByUserName_shouldReturnTrainer() {
        final var username = "john.doe";
        final var entity = new TrainerEntity();
        final var expected = new Trainer();
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(entity));
        when(trainerMapper.toTrainer(entity)).thenReturn(expected);
        final var result = trainerService.getTrainerByUserName(username);

        assertEquals(expected, result);
        verify(trainerRepository).findByUserUsername(username);
        verify(trainerMapper).toTrainer(entity);
    }

    @Test
    void getTrainerEntityByUsername_shouldReturnEntity() {
        final var username = "john.doe";
        final var expected = new TrainerEntity();
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(expected));
        final var result = trainerService.getTrainerEntityByUsername(username);

        assertEquals(expected, result);
        verify(trainerRepository).findByUserUsername(username);
    }

    @Test
    void updateTrainer_shouldReturnUpdatedTrainer() {
        final var username = "john.doe";
        final var specialization = TrainingType.FITNESS;
        final var trainer = new Trainer();
        trainer.setId(UUID.randomUUID());
        trainer.setUsername(username);
        trainer.setFirstName("John");
        trainer.setLastName("Smith");
        trainer.setActive(true);
        trainer.setSpecialization(specialization);
        final var entity = new TrainerEntity();
        final var userEntity = new UserEntity();
        entity.setUser(userEntity);
        final var trainingTypeEntity = new TrainingTypesEntity();
        final var expected = new Trainer();
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(entity));
        when(trainingTypesService.getTrainingType(specialization)).thenReturn(trainingTypeEntity);
        when(trainerRepository.save(entity)).thenReturn(entity);
        when(trainerMapper.toTrainer(entity)).thenReturn(expected);
        final var result = trainerService.updateTrainer(trainer);

        assertEquals(expected, result);
        assertEquals("John", userEntity.getFirstName());
        assertEquals("Smith", userEntity.getLastName());
        assertTrue(userEntity.getIsActive());
        assertSame(trainingTypeEntity, entity.getTrainingType());
        verify(trainerRepository).findByUserUsername(username);
        verify(trainingTypesService).getTrainingType(specialization);
        verify(trainerRepository).save(entity);
        verify(trainerMapper).toTrainer(entity);
    }

    @Test
    void updateTrainer_shouldThrowExceptionWhenIdIsNull() {
        final var trainer = new Trainer();

        assertThrows(IllegalArgumentException.class, () -> trainerService.updateTrainer(trainer));
        verifyNoInteractions(trainerMapper, userService, trainerRepository, trainingTypesService);
    }

    @Test
    void getTrainerEntityByUsername_shouldThrowExceptionWhenNotFound() {
        final var username = "john.doe";
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainerService.getTrainerEntityByUsername(username));
        verify(trainerRepository).findByUserUsername(username);
    }

    @Test
    void getTrainerByUserName_shouldThrowExceptionWhenNotFound() {
        final var username = "john.doe";
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainerService.getTrainerByUserName(username));
        verify(trainerRepository).findByUserUsername(username);
        verifyNoInteractions(trainerMapper);
    }

    @Test
    void getTrainerTrainees_shouldReturnTrainees() {
        final var username = "john.doe";
        final var trainerEntity = new TrainerEntity();
        final var traineeEntity = new TraineeEntity();
        final var expectedTrainee = mock(TraineeProfileResponse.class);
        trainerEntity.setTrainees(Set.of(traineeEntity));
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(trainerEntity));
        when(traineeMapper.toTraineeProfileResponse(traineeEntity)).thenReturn(expectedTrainee);
        final var result = trainerService.getTrainerTrainees(username);

        assertEquals(1, result.size());
        assertEquals(expectedTrainee, result.get(0));
        verify(trainerRepository).findByUserUsername(username);
        verify(traineeMapper).toTraineeProfileResponse(traineeEntity);
    }

    @Test
    void getTrainerTrainees_shouldReturnEmptyListWhenNoTraineesAssigned() {
        final var username = "john.doe";
        final var trainerEntity = new TrainerEntity();
        trainerEntity.setTrainees(Set.of());
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(trainerEntity));
        final var result = trainerService.getTrainerTrainees(username);

        assertTrue(result.isEmpty());
        verify(trainerRepository).findByUserUsername(username);
        verifyNoInteractions(traineeMapper);
    }

    @Test
    void getTrainerTrainees_shouldThrowExceptionWhenTrainerNotFound() {
        final var username = "john.doe";
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainerService.getTrainerTrainees(username));
        verify(trainerRepository).findByUserUsername(username);
        verifyNoInteractions(traineeMapper);
    }

    @Test
    void getTrainerProfile_shouldReturnProfile() {
        final var username = "john.doe";
        final var trainerEntity = new TrainerEntity();
        final var trainer = new Trainer();
        final var expected = new GetTrainerProfileResponse();
        trainerEntity.setTrainees(Set.of());
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(trainerEntity));
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(trainer);
        when(trainerMapper.toGetTrainerProfileResponse(trainer, java.util.List.of())).thenReturn(expected);
        final var result = trainerService.getTrainerProfile(username);

        assertEquals(expected, result);
        verify(trainerMapper).toTrainer(trainerEntity);
        verify(trainerMapper).toGetTrainerProfileResponse(trainer, java.util.List.of());
    }

    @Test
    void updateTrainerProfile_shouldReturnUpdatedProfile() {
        final var username = "john.doe";
        final var trainerId = UUID.randomUUID();
        final var request = mock(UpdateTrainerProfileRequest.class);
        final var trainerEntity = new TrainerEntity();
        final var userEntity = new UserEntity();
        trainerEntity.setUser(userEntity);
        trainerEntity.setTrainees(Set.of());
        final var oldTrainer = new Trainer();
        oldTrainer.setId(trainerId);
        oldTrainer.setUsername(username);
        oldTrainer.setPassword("oldPassword");
        final var updatedTrainer = new Trainer();
        updatedTrainer.setUsername(username);
        updatedTrainer.setFirstName("John");
        updatedTrainer.setLastName("Smith");
        updatedTrainer.setActive(true);
        updatedTrainer.setSpecialization(TrainingType.FITNESS);
        final var trainingTypeEntity = new TrainingTypesEntity();
        final var expectedTrainer = new Trainer();
        expectedTrainer.setId(trainerId);
        expectedTrainer.setUsername(username);
        final var expected = new UpdateTrainerResponse();
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(trainerEntity));
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(oldTrainer, expectedTrainer);
        when(trainerMapper.toTrainer(request)).thenReturn(updatedTrainer);
        when(trainingTypesService.getTrainingType(TrainingType.FITNESS)).thenReturn(trainingTypeEntity);
        when(trainerRepository.save(trainerEntity)).thenReturn(trainerEntity);
        when(trainerMapper.toUpdateTrainerResponse(expectedTrainer, java.util.List.of())).thenReturn(expected);
        final var result = trainerService.updateTrainerProfile(username, request);

        assertEquals(expected, result);
        assertEquals(trainerId, updatedTrainer.getId());
        assertEquals("oldPassword", oldTrainer.getPassword());
        assertEquals("John", userEntity.getFirstName());
        assertEquals("Smith", userEntity.getLastName());
        assertTrue(userEntity.getIsActive());
        verify(trainerMapper).toTrainer(request);
        verify(trainerMapper).toUpdateTrainerResponse(expectedTrainer, java.util.List.of());
    }

    @Test
    void updateTrainerProfile_shouldThrowExceptionWhenTrainerNotFound() {
        final var username = "john.doe";
        final var request = mock(UpdateTrainerProfileRequest.class);
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainerService.updateTrainerProfile(username, request));
        verify(trainerRepository).findByUserUsername(username);
        verifyNoInteractions(trainerMapper, trainingTypesService, traineeMapper);
    }
}
