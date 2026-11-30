package com.task.gymproject.service.impl;

import com.task.gymproject.dto.Trainee;
import com.task.gymproject.dto.Trainer;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.mapper.TraineeMapper;
import com.task.gymproject.mapper.TrainerMapper;
import com.task.gymproject.mapper.UserMapper;
import com.task.gymproject.repository.jpa.TraineeRepository;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.service.api.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.mockito.Mockito.when;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TraineeMapper traineeMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainerMapper trainerMapper;

    @InjectMocks
    private TraineeServiceImpl traineeService;

    @Test
    void createTrainee_shouldReturnCreatedTrainee() {
        final var firstName = "John";
        final var lastName = "Doe";
        final var dateOfBirth = LocalDate.of(1995, 5, 15);
        final var address = "New York";
        final var userEntity = new UserEntity();
        final var savedEntity = new TraineeEntity();
        final var expected = new Trainee();
        when(userService.initializeUser(firstName, lastName)).thenReturn(userEntity);
        when(traineeRepository.save(any(TraineeEntity.class))).thenReturn(savedEntity);
        when(traineeMapper.toTrainee(savedEntity)).thenReturn(expected);
        final var result = traineeService.createTrainee(firstName, lastName, dateOfBirth, address);

        assertEquals(expected, result);
        verify(userService).initializeUser(firstName, lastName);
        verify(traineeRepository).save(any(TraineeEntity.class));
        verify(traineeMapper).toTrainee(savedEntity);
    }

    @Test
    void getTraineeEntityByUsername_shouldReturnEntity() {
        final var username = "john.doe";
        final var expected = new TraineeEntity();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(expected));
        final var result = traineeService.getTraineeEntityByUsername(username);

        assertEquals(expected, result);
    }

    @Test
    void getTraineeByUserName_shouldReturnTrainee() {
        final var username = "john.doe";
        final var traineeEntity = new TraineeEntity();
        final var expectedTrainee = new Trainee();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(traineeMapper.toTrainee(traineeEntity)).thenReturn(expectedTrainee);
        final var actualTrainee = traineeService.getTraineeByUserName(username);

        assertSame(expectedTrainee, actualTrainee);
        verify(traineeRepository).findByUserUsername(username);
        verify(traineeMapper).toTrainee(traineeEntity);
    }

    @Test
    void updateTrainee_shouldReturnUpdatedTrainee() {
        final var trainee = new Trainee();
        trainee.setId(UUID.randomUUID());
        final var entity = new TraineeEntity();
        final var userEntity = new UserEntity();
        final var updatedTrainee = new Trainee();
        when(traineeMapper.toTraineeEntity(trainee)).thenReturn(entity);
        when(userMapper.toUser(entity.getUser())).thenReturn(new com.task.gymproject.dto.User());
        when(userService.updateUser(any())).thenReturn(userEntity);
        when(traineeRepository.save(entity)).thenReturn(entity);
        when(traineeMapper.toTrainee(entity)).thenReturn(updatedTrainee);
        final var result = traineeService.updateTrainee(trainee);

        assertEquals(updatedTrainee, result);
        verify(userService).updateUser(any());
        verify(traineeRepository).save(entity);
    }

    @Test
    void deleteTrainee_shouldDeleteTrainee() {
        final var username = "john.doe";
        final var entity = new TraineeEntity();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(entity));
        traineeService.deleteTrainee(username);

        verify(traineeRepository).findByUserUsername(username);
        verify(traineeRepository).delete(entity);
    }

    @Test
    void getNotAssignedTrainers_shouldReturnTrainers() {
        final var username = "john.doe";
        final var traineeEntity = new TraineeEntity();
        final var trainerEntity = new TrainerEntity();
        final var expectedTrainer = new Trainer();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findNotAssignedTrainers(username)).thenReturn(List.of(trainerEntity));
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(expectedTrainer);
        final var result = traineeService.getNotAssignedTrainers(username);

        assertEquals(1, result.size());
        assertEquals(expectedTrainer, result.get(0));
        verify(trainerRepository).findNotAssignedTrainers(username);
        verify(trainerMapper).toTrainer(trainerEntity);
    }

    @Test
    void updateTrainersList_shouldReturnUpdatedTrainers() {
        final var traineeUsername = "john.doe";
        final var trainerUsername = "jane.smith";
        final var traineeEntity = new TraineeEntity();
        final var trainer = new Trainer();
        trainer.setUsername(trainerUsername);
        final var trainerEntity = new TrainerEntity();
        final var expectedTrainer = new Trainer();
        when(traineeRepository.findByUserUsername(traineeUsername)).thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findByUserUsernameIn(Set.of(trainerUsername))).thenReturn(List.of(trainerEntity));
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(expectedTrainer);
        final var result = traineeService.updateTrainersList(traineeUsername, List.of(trainer));

        assertEquals(1, result.size());
        assertEquals(expectedTrainer, result.get(0));
        verify(trainerRepository).findByUserUsernameIn(Set.of(trainerUsername));
    }

    @Test
    void updateTrainee_shouldThrowExceptionWhenIdIsNull() {
        final var trainee = new Trainee();

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainee(trainee));
        verifyNoInteractions(traineeMapper, userService, userMapper);
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainersList("john.doe", null));
        verifyNoInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenTrainerIsNull() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));
        final var trainers = Arrays.asList((Trainer) null);

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainersList(username, trainers));
        verify(traineeRepository).findByUserUsername(username);
        verifyNoInteractions(trainerRepository);
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenTrainerUsernameIsNull() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));
        final var trainer = new Trainer();
        trainer.setUsername(null);

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainersList(username, List.of(trainer)));
        verifyNoInteractions(trainerRepository);
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenTrainerUsernameIsBlank() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));
        final var trainer = new Trainer();
        trainer.setUsername("   ");

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainersList(username, List.of(trainer)));
        verifyNoInteractions(trainerRepository);
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenTraineeAssignsThemselves() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));
        final var trainer = new Trainer();
        trainer.setUsername(username);

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainersList(username, List.of(trainer)));
        verifyNoInteractions(trainerRepository);
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenSomeTrainersNotFound() {
        final var traineeUsername = "john.doe";
        final var firstTrainer = new Trainer();
        firstTrainer.setUsername("trainer.one");
        final var secondTrainer = new Trainer();
        secondTrainer.setUsername("trainer.two");
        when(traineeRepository.findByUserUsername(traineeUsername)).thenReturn(Optional.of(new TraineeEntity()));
        final var trainerEntity = new TrainerEntity();
        when(trainerRepository.findByUserUsernameIn(Set.of("trainer.one", "trainer.two"))).thenReturn(List.of(trainerEntity));

        assertThrows(EntityNotFoundException.class, () -> traineeService.updateTrainersList(traineeUsername, List.of(firstTrainer, secondTrainer)));
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenTraineeNotFound() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.updateTrainersList(username, List.of()));
        verify(traineeRepository).findByUserUsername(username);
        verifyNoInteractions(trainerRepository);
    }

    @Test
    void getTraineeEntityByUsername_shouldThrowExceptionWhenTraineeNotFound() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.getTraineeEntityByUsername(username));
        verify(traineeRepository).findByUserUsername(username);
    }

    @Test
    void getTraineeByUserName_shouldThrowExceptionWhenTraineeNotFound() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.getTraineeByUserName(username));
        verify(traineeRepository).findByUserUsername(username);
        verifyNoInteractions(traineeMapper);
    }

}
