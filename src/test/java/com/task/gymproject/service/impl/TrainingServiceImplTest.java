package com.task.gymproject.service.impl;

import com.task.gymproject.dto.TraineeTrainingCriteria;
import com.task.gymproject.dto.TrainerTrainingCriteria;
import com.task.gymproject.dto.Training;
import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.*;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.mapper.TrainingMapper;
import com.task.gymproject.repository.jpa.TraineeRepository;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.repository.jpa.TrainingRepository;
import com.task.gymproject.request.GetTraineeTrainingListRequest;
import com.task.gymproject.request.GetTrainerTrainingListRequest;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @InjectMocks
    private TrainingServiceImpl trainingService;

    @Test
    void createTraining_shouldSaveTraining() {
        final var traineeUsername = "john.doe";
        final var trainerUsername = "jane.smith";
        final var training = new Training();
        training.setTraineeUsername(traineeUsername);
        training.setTrainerUsername(trainerUsername);
        final var traineeUser = new UserEntity();
        traineeUser.setUsername(traineeUsername);
        final var trainerUser = new UserEntity();
        trainerUser.setUsername(trainerUsername);
        final var trainingType = new TrainingTypesEntity();
        final var traineeEntity = new TraineeEntity();
        traineeEntity.setUser(traineeUser);
        traineeEntity.setTrainers(new HashSet<>());
        final var trainerEntity = new TrainerEntity();
        trainerEntity.setUser(trainerUser);
        trainerEntity.setTrainingType(trainingType);
        final var trainingEntity = new TrainingEntity();
        when(traineeService.getTraineeEntityByUsername(traineeUsername)).thenReturn(traineeEntity);
        when(trainerService.getTrainerEntityByUsername(trainerUsername)).thenReturn(trainerEntity);
        when(trainingMapper.toTrainingEntity(training)).thenReturn(trainingEntity);
        trainingService.createTraining(training);

        assertSame(traineeEntity, trainingEntity.getTrainee());
        assertSame(trainerEntity, trainingEntity.getTrainer());
        assertSame(trainingType, trainingEntity.getTrainingType());
        verify(traineeService).addTrainer(traineeUsername, trainerEntity);
        verify(trainingRepository).save(trainingEntity);
    }

    @Test
    void getTraineeTrainings_shouldReturnTrainings() {
        final var username = "john.doe";
        final var criteria = new TraineeTrainingCriteria();
        final var traineeEntity = new TraineeEntity();
        final var entity = new TrainingEntity();
        final var expected = new Training();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(trainingRepository.findTraineeTrainings(username, null, null, "", "")).thenReturn(List.of(entity));
        when(trainingMapper.toTraining(entity)).thenReturn(expected);
        final var result = trainingService.getTraineeTrainings(username, criteria);

        assertEquals(1, result.size());
        assertEquals(expected, result.get(0));
        verify(traineeRepository).findByUserUsername(username);
        verify(trainingRepository).findTraineeTrainings(username, null, null, "", "");
        verify(trainingMapper).toTraining(entity);
    }

    @Test
    void getTraineeTrainings_shouldThrowExceptionWhenTraineeNotFound() {
        final var username = "john.doe";
        final var criteria = new TraineeTrainingCriteria();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainingService.getTraineeTrainings(username, criteria));
        verifyNoInteractions(trainingRepository, trainingMapper);
    }

    @Test
    void getTraineeTrainings_shouldThrowExceptionWhenFromDateAfterToDate() {
        final var username = "john.doe";
        final var criteria = new TraineeTrainingCriteria();
        criteria.setFromDate(LocalDate.of(2025, 10, 20));
        criteria.setToDate(LocalDate.of(2025, 10, 10));
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));

        assertThrows(IllegalArgumentException.class, () -> trainingService.getTraineeTrainings(username, criteria));
        verifyNoInteractions(trainingRepository, trainingMapper);
    }

    @Test
    void getTraineeTrainings_shouldTrimAndNormalizeTrainerUsername() {
        final var username = "john.doe";
        final var criteria = new TraineeTrainingCriteria();
        criteria.setTrainerUsername("  JANE.SMITH  ");
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));
        when(trainingRepository.findTraineeTrainings(username, null, null, "jane.smith", "")).thenReturn(List.of());
        final var result = trainingService.getTraineeTrainings(username, criteria);

        assertTrue(result.isEmpty());
        verify(trainingRepository).findTraineeTrainings(username, null, null, "jane.smith", "");
    }

    @Test
    void getTraineeTrainings_shouldNormalizeTrainingType() {
        final var username = "john.doe";
        final var criteria = new TraineeTrainingCriteria();
        criteria.setTrainingType(TrainingType.FITNESS);
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));
        when(trainingRepository.findTraineeTrainings(username, null, null, "", "fitness")).thenReturn(List.of());
        final var result = trainingService.getTraineeTrainings(username, criteria);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(trainingRepository).findTraineeTrainings(username, null, null, "", "fitness");
    }

    @Test
    void getTrainerTrainings_shouldReturnTrainings() {
        final var username = "jane.smith";
        final var criteria = new TrainerTrainingCriteria();
        final var trainerEntity = new TrainerEntity();
        final var entity = new TrainingEntity();
        final var expected = new Training();
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(trainerEntity));
        when(trainingRepository.findTrainerTrainings(username, null, null, "")).thenReturn(List.of(entity));
        when(trainingMapper.toTraining(entity)).thenReturn(expected);
        final var result = trainingService.getTrainerTrainings(username, criteria);

        assertEquals(1, result.size());
        assertEquals(expected, result.get(0));
        verify(trainerRepository).findByUserUsername(username);
        verify(trainingRepository).findTrainerTrainings(username, null, null, "");
        verify(trainingMapper).toTraining(entity);
    }

    @Test
    void getTrainerTrainings_shouldThrowExceptionWhenTrainerNotFound() {
        final var username = "jane.smith";
        final var criteria = new TrainerTrainingCriteria();
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainingService.getTrainerTrainings(username, criteria));
        verifyNoInteractions(trainingRepository, trainingMapper);
    }

    @Test
    void getTrainerTrainings_shouldThrowExceptionWhenFromDateAfterToDate() {
        final var username = "jane.smith";
        final var criteria = new TrainerTrainingCriteria();
        criteria.setFromDate(LocalDate.of(2025, 10, 20));
        criteria.setToDate(LocalDate.of(2025, 10, 10));
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(new TrainerEntity()));

        assertThrows(IllegalArgumentException.class, () -> trainingService.getTrainerTrainings(username, criteria));
        verifyNoInteractions(trainingRepository, trainingMapper);
    }

    @Test
    void getTrainerTrainings_shouldTrimAndNormalizeTraineeUsername() {
        final var username = "jane.smith";
        final var criteria = new TrainerTrainingCriteria();
        criteria.setTraineeUsername("  JOHN.DOE  ");
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(new TrainerEntity()));
        when(trainingRepository.findTrainerTrainings(username, null, null, "john.doe")).thenReturn(List.of());
        final var result = trainingService.getTrainerTrainings(username, criteria);

        assertTrue(result.isEmpty());
        verify(trainingRepository).findTrainerTrainings(username, null, null, "john.doe");
    }

    @Test
    void getTrainerTrainings_shouldPassEmptyStringWhenTraineeUsernameIsBlank() {
        final var username = "jane.smith";
        final var criteria = new TrainerTrainingCriteria();
        criteria.setTraineeUsername("   ");
        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(new TrainerEntity()));
        when(trainingRepository.findTrainerTrainings(username, null, null, "")).thenReturn(List.of());
        trainingService.getTrainerTrainings(username, criteria);
        verify(trainingRepository).findTrainerTrainings(username, null, null, "");
    }

    @Test
    void getTraineeTrainingList_shouldReturnTrainingListResponse() {
        final var username = "john.doe";
        final var request = mock(GetTraineeTrainingListRequest.class);
        final var criteria = new TraineeTrainingCriteria();
        final var entity = new TrainingEntity();
        final var expectedProfile = mock(com.task.gymproject.response.TrainingProfileResponseTrainee.class);
        when(trainingMapper.toTraineeTrainingCriteria(request)).thenReturn(criteria);
        when(trainingRepository.findTraineeTrainings(username, null, null, "", "")).thenReturn(List.of(entity));
        when(trainingMapper.toTrainingProfileResponseTrainee(entity)).thenReturn(expectedProfile);
        final var result = trainingService.getTraineeTrainingList(username, request);

        assertNotNull(result);
        assertEquals(1, result.getTrainingProfiles().size());
        verify(trainingMapper).toTraineeTrainingCriteria(request);
        verify(trainingRepository).findTraineeTrainings(username, null, null, "", "");
        verify(trainingMapper).toTrainingProfileResponseTrainee(entity);
    }

    @Test
    void getTraineeTrainingList_shouldNormalizeFilters() {
        final var username = "john.doe";
        final var request = mock(GetTraineeTrainingListRequest.class);
        final var criteria = new TraineeTrainingCriteria();
        criteria.setTrainerUsername("  JANE.SMITH  ");
        criteria.setTrainingType(TrainingType.FITNESS);
        when(trainingMapper.toTraineeTrainingCriteria(request)).thenReturn(criteria);
        when(trainingRepository.findTraineeTrainings(username, null, null, "jane.smith", "fitness"))
                .thenReturn(List.of());
        final var result = trainingService.getTraineeTrainingList(username, request);

        assertNotNull(result);
        verify(trainingRepository).findTraineeTrainings(username, null, null, "jane.smith", "fitness");
        verifyNoInteractions(traineeService, trainerService);
    }

    @Test
    void getTraineeTrainingList_shouldReturnEmptyResponseWhenNoTrainingsFound() {
        final var username = "john.doe";
        final var request = mock(GetTraineeTrainingListRequest.class);
        final var criteria = new TraineeTrainingCriteria();
        when(trainingMapper.toTraineeTrainingCriteria(request)).thenReturn(criteria);
        when(trainingRepository.findTraineeTrainings(username, null, null, "", "")).thenReturn(List.of());
        final var result = trainingService.getTraineeTrainingList(username, request);

        assertNotNull(result);
        verify(trainingMapper, never()).toTrainingProfileResponseTrainee(any());
    }

    @Test
    void getTrainerTrainingList_shouldReturnTrainingListResponse() {
        final var username = "jane.smith";
        final var request = mock(GetTrainerTrainingListRequest.class);
        final var criteria = new TrainerTrainingCriteria();
        final var entity = new TrainingEntity();
        final var expectedProfile = mock(com.task.gymproject.response.TrainingProfileResponseTrainer.class);
        when(trainingMapper.toTrainerTrainingCriteria(request)).thenReturn(criteria);
        when(trainingRepository.findTrainerTrainings(username, null, null, "")).thenReturn(List.of(entity));
        when(trainingMapper.toTrainingProfileResponseTrainer(entity)).thenReturn(expectedProfile);
        final var result = trainingService.getTrainerTrainingList(username, request);

        assertNotNull(result);
        assertEquals(1, result.getTrainingProfiles().size());
        verify(trainingMapper).toTrainerTrainingCriteria(request);
        verify(trainingRepository).findTrainerTrainings(username, null, null, "");
        verify(trainingMapper).toTrainingProfileResponseTrainer(entity);
    }

    @Test
    void getTrainerTrainingList_shouldNormalizeTraineeUsername() {
        final var username = "jane.smith";
        final var request = mock(GetTrainerTrainingListRequest.class);
        final var criteria = new TrainerTrainingCriteria();
        criteria.setTraineeUsername("  JOHN.DOE  ");
        when(trainingMapper.toTrainerTrainingCriteria(request)).thenReturn(criteria);
        when(trainingRepository.findTrainerTrainings(username, null, null, "john.doe")).thenReturn(List.of());
        final var result = trainingService.getTrainerTrainingList(username, request);

        assertNotNull(result);
        verify(trainingRepository).findTrainerTrainings(username, null, null, "john.doe");
    }

    @Test
    void getTrainerTrainingList_shouldReturnEmptyResponseWhenNoTrainingsFound() {
        final var username = "jane.smith";
        final var request = mock(GetTrainerTrainingListRequest.class);
        final var criteria = new TrainerTrainingCriteria();
        when(trainingMapper.toTrainerTrainingCriteria(request)).thenReturn(criteria);
        when(trainingRepository.findTrainerTrainings(username, null, null, "")).thenReturn(List.of());
        final var result = trainingService.getTrainerTrainingList(username, request);

        assertNotNull(result);
        verify(trainingMapper, never()).toTrainingProfileResponseTrainer(any());
    }
}
