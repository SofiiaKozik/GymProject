package com.task.gymproject.service.impl;

import com.task.gymproject.dto.Trainer;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.dto.User;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundExeption;
import com.task.gymproject.mapper.TrainerMapper;
import com.task.gymproject.mapper.TrainingTypeMapper;
import com.task.gymproject.mapper.UserMapper;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.service.api.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserService userService;

    @Mock
    private TrainingTypeMapper trainingTypeMapper;

    @Mock
    private TrainerMapper trainerMapper;

    @Mock
    private TrainerRepository trainerRepository;

    @InjectMocks
    private TrainerServiceImpl trainerService;


    @Test
    void createTrainer_shouldReturnCreatedTrainer() {
        final var firstName = "John";
        final var lastName = "Doe";
        final var specialization = TrainingType.FITNESS;
        final var userEntity = new UserEntity();
        final var trainerEntity = new TrainerEntity();
        final var expected = new Trainer();
        when(userService.initializeUser(firstName, lastName)).thenReturn(userEntity);
        when(trainingTypeMapper.toEntity(specialization)).thenReturn(null);
        when(trainerRepository.save(any(TrainerEntity.class))).thenReturn(trainerEntity);
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(expected);
        final var result = trainerService.createTrainer(firstName, lastName, specialization);

        assertEquals(expected, result);
        verify(userService).initializeUser(firstName, lastName);
        verify(trainingTypeMapper).toEntity(specialization);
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
        final var trainer = new Trainer();
        trainer.setId(UUID.randomUUID());
        final var entity = new TrainerEntity();
        entity.setUser(new UserEntity());
        final var user = new User();
        final var updatedUser = new UserEntity();
        final var expected = new Trainer();
        when(trainerMapper.toTrainerEntity(trainer)).thenReturn(entity);
        when(userMapper.toUser(entity.getUser())).thenReturn(user);
        when(userService.updateUser(user)).thenReturn(updatedUser);
        when(trainerRepository.save(entity)).thenReturn(entity);
        when(trainerMapper.toTrainer(entity)).thenReturn(expected);
        final var result = trainerService.updateTrainer(trainer);

        assertEquals(expected, result);
        verify(trainerMapper).toTrainerEntity(trainer);
        verify(userService).updateUser(user);
        verify(trainerRepository).save(entity);
        verify(trainerMapper).toTrainer(entity);
    }

    @Test
    void updateTrainer_shouldThrowExceptionWhenIdIsNull() {
        final var trainer = new Trainer();

        assertThrows(IllegalArgumentException.class, () -> trainerService.updateTrainer(trainer));
        verifyNoInteractions(trainerMapper,
                userMapper,
                userService,
                trainerRepository);
    }


    @Test
    void getTrainerEntityByUsername_shouldThrowExceptionWhenNotFound() {
        final var username = "john.doe";
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundExeption.class, () -> trainerService.getTrainerEntityByUsername(username));
        verify(trainerRepository).findByUserUsername(username);
    }


    @Test
    void getTrainerByUserName_shouldThrowExceptionWhenNotFound() {
        final var username = "john.doe";
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundExeption.class, () -> trainerService.getTrainerByUserName(username));
        verify(trainerRepository).findByUserUsername(username);
        verifyNoInteractions(trainerMapper);
    }

}
