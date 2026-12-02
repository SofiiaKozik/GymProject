package com.task.gymproject.service.impl;


import com.task.gymproject.dto.TraineeTrainingCriteria;
import com.task.gymproject.dto.TrainerTrainingCriteria;
import com.task.gymproject.dto.Training;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.entity.TrainingEntity;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.mapper.TrainingMapper;
import com.task.gymproject.repository.jpa.TrainingRepository;
import com.task.gymproject.service.api.TraineeService;
import com.task.gymproject.service.api.TrainerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    @Mock
    private TrainingMapper trainingMapper;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainingRepository trainingRepository;

    @InjectMocks
    private TrainingServiceImpl trainingService;


    @Test
    void createTraining_shouldSaveTraining() {
        final var traineeUsername = "john.doe";
        final var trainerUsername = "jane.smith";
        final var training = new Training();
        final var traineeUser = new UserEntity();
        traineeUser.setUsername(traineeUsername);
        final var trainerUser = new UserEntity();
        trainerUser.setUsername(trainerUsername);
        final var traineeEntity = new TraineeEntity();
        traineeEntity.setUser(traineeUser);
        traineeEntity.setTrainers(new HashSet<>());
        final var trainerEntity = new TrainerEntity();
        trainerEntity.setUser(trainerUser);
        final var trainingEntity = new TrainingEntity();
        final var traineeReference = new TraineeEntity();
        traineeReference.setUser(traineeUser);
        final var trainerReference = new TrainerEntity();
        trainerReference.setUser(trainerUser);
        trainingEntity.setTrainee(traineeReference);
        trainingEntity.setTrainer(trainerReference);
        when(trainingMapper.toTrainingEntity(training)).thenReturn(trainingEntity);
        when(traineeService.getTraineeEntityByUsername(traineeUsername)).thenReturn(traineeEntity);
        when(trainerService.getTrainerEntityByUsername(trainerUsername)).thenReturn(trainerEntity);
        trainingService.createTraining(training);

        assertTrue(traineeEntity.getTrainers().contains(trainerEntity));
        assertSame(traineeEntity, trainingEntity.getTrainee());
        assertSame(trainerEntity, trainingEntity.getTrainer());
        verify(trainingRepository).save(trainingEntity);
    }


    @Test
    void getTraineeTrainings_shouldReturnTrainings() {
        final var username = "john.doe";
        final var criteria = new TraineeTrainingCriteria();
        final var entity = new TrainingEntity();
        final var expected = new Training();
        when(trainingRepository.findTraineeTrainings(eq(username), isNull(), isNull(), isNull(), isNull())).thenReturn(List.of(entity));
        when(trainingMapper.toTraining(entity)).thenReturn(expected);
        final var result = trainingService.getTraineeTrainings(username, criteria);

        assertEquals(1, result.size());
        assertEquals(expected, result.get(0));
        verify(trainingRepository).findTraineeTrainings(username, null, null, null, null);
    }


    @Test
    void getTraineeTrainings_shouldThrowExceptionWhenFromDateAfterToDate() {
        final var criteria = new TraineeTrainingCriteria();
        criteria.setFromDate(LocalDate.of(2025, 10, 20));
        criteria.setToDate(LocalDate.of(2025, 10, 10));

        assertThrows(IllegalArgumentException.class, () -> trainingService.getTraineeTrainings("john.doe", criteria));
        verifyNoInteractions(trainingRepository, trainingMapper);
    }


    @Test
    void getTrainerTrainings_shouldReturnTrainings() {
        final var username = "jane.smith";
        final var criteria = new TrainerTrainingCriteria();
        final var entity = new TrainingEntity();
        final var expected = new Training();
        when(trainingRepository.findTrainerTrainings(eq(username), isNull(), isNull(), isNull())).thenReturn(List.of(entity));
        when(trainingMapper.toTraining(entity)).thenReturn(expected);
        final var result = trainingService.getTrainerTrainings(username, criteria);

        assertEquals(1, result.size());
        assertEquals(expected, result.get(0));
        verify(trainingRepository).findTrainerTrainings(username, null, null, null);
    }


    @Test
    void getTrainerTrainings_shouldThrowExceptionWhenFromDateAfterToDate() {
        final var criteria = new TrainerTrainingCriteria();
        criteria.setFromDate(LocalDate.of(2025, 10, 20));
        criteria.setToDate(LocalDate.of(2025, 10, 10));

        assertThrows(IllegalArgumentException.class, () -> trainingService.getTrainerTrainings("jane.smith", criteria));
        verifyNoInteractions(trainingRepository, trainingMapper);
    }


    @Test
    void getTrainerTrainings_shouldTrimTraineeUsername() {
        final var username = "jane.smith";
        final var criteria = new TrainerTrainingCriteria();
        criteria.setTraineeUsername("  john.doe  ");
        when(trainingRepository.findTrainerTrainings(username, null, null, "john.doe")).thenReturn(List.of());
        final var result = trainingService.getTrainerTrainings(username, criteria);

        assertTrue(result.isEmpty());
        verify(trainingRepository).findTrainerTrainings(username, null, null, "john.doe");
    }

    @Test
    void getTrainerTrainings_shouldPassNullWhenTraineeUsernameIsBlank() {
        final var username = "jane.smith";
        final var criteria = new TrainerTrainingCriteria();
        criteria.setTraineeUsername("   ");
        when(trainingRepository.findTrainerTrainings(username, null, null, null)).thenReturn(List.of());
        trainingService.getTrainerTrainings(username, criteria);

        verify(trainingRepository).findTrainerTrainings(username, null, null, null);
    }

    @Test
    void getTraineeTrainings_shouldPassNullWhenTrainingTypeIsNull() {
        final var username = "john.doe";
        final var criteria = new TraineeTrainingCriteria();
        when(trainingRepository.findTraineeTrainings(username, null, null, null, null)).thenReturn(List.of());
        final var result = trainingService.getTraineeTrainings(username, criteria);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(trainingRepository).findTraineeTrainings(username, null, null, null, null);
    }

}
