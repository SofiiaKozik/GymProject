package com.task.gymproject.service.impl;

import com.task.gymproject.dto.InitializedUser;
import com.task.gymproject.dto.Trainee;
import com.task.gymproject.dto.Trainer;
import com.task.gymproject.entity.Role;
import com.task.gymproject.entity.TraineeEntity;
import com.task.gymproject.entity.TrainerEntity;
import com.task.gymproject.entity.UserEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.mapper.TraineeMapper;
import com.task.gymproject.mapper.TrainerMapper;
import com.task.gymproject.repository.jpa.TraineeRepository;
import com.task.gymproject.repository.jpa.TrainerRepository;
import com.task.gymproject.request.UpdateTraineeProfileRequest;
import com.task.gymproject.response.*;
import com.task.gymproject.service.api.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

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
        final var rawPassword = "generatedPassword";
        final var initializedUser = new InitializedUser(userEntity, rawPassword);
        final var savedEntity = new TraineeEntity();
        final var expected = new Trainee();
        when(userService.initializeUser(firstName, lastName, Role.TRAINEE)).thenReturn(initializedUser);
        when(traineeRepository.save(any(TraineeEntity.class))).thenReturn(savedEntity);
        when(traineeMapper.toTrainee(savedEntity)).thenReturn(expected);
        final var result = traineeService.createTrainee(firstName, lastName, dateOfBirth, address);

        assertSame(expected, result);
        assertEquals(rawPassword, result.getPassword());
        verify(userService).initializeUser(firstName, lastName, Role.TRAINEE);
        verify(traineeRepository).save(any(TraineeEntity.class));
        verify(traineeMapper).toTrainee(savedEntity);
    }

    @Test
    void getTraineeEntityByUsername_shouldReturnEntity() {
        final var username = "john.doe";
        final var expected = new TraineeEntity();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(expected));
        final var result = traineeService.getTraineeEntityByUsername(username);

        assertSame(expected, result);
        verify(traineeRepository).findByUserUsername(username);
    }

    @Test
    void getTraineeByUserName_shouldReturnTrainee() {
        final var username = "john.doe";
        final var traineeEntity = new TraineeEntity();
        final var expected = new Trainee();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(traineeMapper.toTrainee(traineeEntity)).thenReturn(expected);
        final var result = traineeService.getTraineeByUserName(username);

        assertSame(expected, result);
        verify(traineeRepository).findByUserUsername(username);
        verify(traineeMapper).toTrainee(traineeEntity);
    }

    @Test
    void updateTrainee_shouldReturnUpdatedTrainee() {
        final var username = "john.doe";
        final var trainee = new Trainee();
        trainee.setId(UUID.randomUUID());
        trainee.setUsername(username);
        trainee.setFirstName("John");
        trainee.setLastName("Smith");
        trainee.setActive(true);
        trainee.setDateOfBirth(LocalDate.of(1995, 5, 15));
        trainee.setAddress("New York");
        final var entity = new TraineeEntity();
        final var userEntity = new UserEntity();
        entity.setUser(userEntity);
        final var expected = new Trainee();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(entity));
        when(traineeRepository.save(entity)).thenReturn(entity);
        when(traineeMapper.toTrainee(entity)).thenReturn(expected);
        final var result = traineeService.updateTrainee(trainee);

        assertSame(expected, result);
        assertEquals("John", userEntity.getFirstName());
        assertEquals("Smith", userEntity.getLastName());
        assertTrue(userEntity.getIsActive());
        assertEquals(LocalDate.of(1995, 5, 15), entity.getDateOfBirth());
        assertEquals("New York", entity.getAddress());
        verify(traineeRepository).findByUserUsername(username);
        verify(traineeRepository).save(entity);
        verify(traineeMapper).toTrainee(entity);
    }

    @Test
    void updateTrainee_shouldThrowExceptionWhenIdIsNull() {
        final var trainee = new Trainee();

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainee(trainee));
        verifyNoInteractions(traineeRepository, traineeMapper);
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
        final var expected = new Trainer();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findNotAssignedTrainers(username)).thenReturn(List.of(trainerEntity));
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(expected);
        final var result = traineeService.getNotAssignedTrainers(username);

        assertEquals(1, result.size());
        assertSame(expected, result.get(0));
        verify(traineeRepository).findByUserUsername(username);
        verify(trainerRepository).findNotAssignedTrainers(username);
        verify(trainerMapper).toTrainer(trainerEntity);
    }

    @Test
    void getNotAssignedTrainers_shouldReturnEmptyListWhenNoTrainersFound() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));
        when(trainerRepository.findNotAssignedTrainers(username)).thenReturn(List.of());
        final var result = traineeService.getNotAssignedTrainers(username);

        assertTrue(result.isEmpty());
        verify(traineeRepository).findByUserUsername(username);
        verify(trainerRepository).findNotAssignedTrainers(username);
        verifyNoInteractions(trainerMapper);
    }

    @Test
    void updateTrainersList_shouldReturnUpdatedTrainers() {
        final var traineeUsername = "john.doe";
        final var trainerUsername = "jane.smith";
        final var traineeEntity = new TraineeEntity();
        final var trainerEntity = new TrainerEntity();
        final var expected = new Trainer();
        when(traineeRepository.findByUserUsername(traineeUsername)).thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findByUserUsernameIn(Set.of(trainerUsername))).thenReturn(List.of(trainerEntity));
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(expected);
        final var result = traineeService.updateTrainersList(traineeUsername, List.of(trainerUsername));

        assertEquals(1, result.size());
        assertSame(expected, result.get(0));
        assertEquals(Set.of(trainerEntity), traineeEntity.getTrainers());
        verify(traineeRepository).findByUserUsername(traineeUsername);
        verify(trainerRepository).findByUserUsernameIn(Set.of(trainerUsername));
        verify(trainerMapper).toTrainer(trainerEntity);
    }

    @Test
    void updateTrainersList_shouldReturnEmptyListWhenNoTrainersProvided() {
        final var username = "john.doe";
        final var traineeEntity = new TraineeEntity();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        final var result = traineeService.updateTrainersList(username, List.of());

        assertTrue(result.isEmpty());
        assertTrue(traineeEntity.getTrainers().isEmpty());
        verify(traineeRepository).findByUserUsername(username);
        verifyNoInteractions(trainerRepository, trainerMapper);
    }

    @Test
    void updateTrainersList_shouldRemoveDuplicateUsernames() {
        final var traineeUsername = "john.doe";
        final var trainerUsername = "jane.smith";
        final var traineeEntity = new TraineeEntity();
        final var trainerEntity = new TrainerEntity();
        when(traineeRepository.findByUserUsername(traineeUsername)).thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findByUserUsernameIn(Set.of(trainerUsername))).thenReturn(List.of(trainerEntity));
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(new Trainer());
        final var result = traineeService.updateTrainersList(traineeUsername, List.of(trainerUsername, trainerUsername));

        assertEquals(1, result.size());
        assertEquals(1, traineeEntity.getTrainers().size());
        verify(trainerRepository, times(1)).findByUserUsernameIn(Set.of(trainerUsername));
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainersList("john.doe", null));
        verifyNoInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenUsernameIsNull() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainersList(username, Arrays.asList((String) null)));
        verify(traineeRepository).findByUserUsername(username);
        verifyNoInteractions(trainerRepository);
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenUsernameIsBlank() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(new TraineeEntity()));

        assertThrows(IllegalArgumentException.class, () -> traineeService.updateTrainersList(username, List.of("   ")));
        verify(traineeRepository).findByUserUsername(username);
        verifyNoInteractions(trainerRepository);
    }

    @Test
    void updateTrainersList_shouldThrowExceptionWhenSomeTrainersNotFound() {
        final var traineeUsername = "john.doe";
        final var firstTrainer = "trainer.one";
        final var secondTrainer = "trainer.two";
        when(traineeRepository.findByUserUsername(traineeUsername)).thenReturn(Optional.of(new TraineeEntity()));
        when(trainerRepository.findByUserUsernameIn(Set.of(firstTrainer, secondTrainer))).thenReturn(List.of(new TrainerEntity()));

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

    @Test
    void getTraineeTrainers_shouldReturnTrainers() {
        final var username = "john.doe";
        final var traineeEntity = new TraineeEntity();
        final var trainerEntity = new TrainerEntity();
        final var expected = new TrainerProfileResponse();
        traineeEntity.setTrainers(Set.of(trainerEntity));
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(trainerMapper.toTrainerProfileResponse(trainerEntity)).thenReturn(expected);
        final var result = traineeService.getTraineeTrainers(username);

        assertEquals(1, result.size());
        assertSame(expected, result.get(0));
        verify(traineeRepository).findByUserUsername(username);
        verify(trainerMapper).toTrainerProfileResponse(trainerEntity);
    }

    @Test
    void getTraineeTrainers_shouldReturnEmptyListWhenNoTrainersAssigned() {
        final var username = "john.doe";
        final var traineeEntity = new TraineeEntity();
        traineeEntity.setTrainers(new HashSet<>());
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        final var result = traineeService.getTraineeTrainers(username);

        assertTrue(result.isEmpty());
        verify(traineeRepository).findByUserUsername(username);
        verifyNoInteractions(trainerMapper);
    }

    @Test
    void getTraineeTrainers_shouldThrowExceptionWhenTraineeNotFound() {
        final var username = "john.doe";
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.getTraineeTrainers(username));
        verify(traineeRepository).findByUserUsername(username);
        verifyNoInteractions(trainerMapper);
    }

    @Test
    void addTrainer_shouldAddTrainerWhenNotAlreadyAssigned() {
        final var username = "john.doe";
        final var traineeEntity = new TraineeEntity();
        traineeEntity.setTrainers(new HashSet<>());
        final var trainerEntity = new TrainerEntity();
        trainerEntity.setId(UUID.randomUUID());
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        traineeService.addTrainer(username, trainerEntity);

        assertTrue(traineeEntity.getTrainers().contains(trainerEntity));
        verify(traineeRepository).findByUserUsername(username);
    }

    @Test
    void addTrainer_shouldNotAddTrainerWhenAlreadyAssigned() {
        final var username = "john.doe";
        final var trainerEntity = new TrainerEntity();
        trainerEntity.setId(UUID.randomUUID());
        final var traineeEntity = new TraineeEntity();
        traineeEntity.setTrainers(new HashSet<>(Set.of(trainerEntity)));
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        traineeService.addTrainer(username, trainerEntity);

        assertEquals(1, traineeEntity.getTrainers().size());
        assertTrue(traineeEntity.getTrainers().contains(trainerEntity));
        verify(traineeRepository).findByUserUsername(username);
    }

    @Test
    void addTrainer_shouldThrowExceptionWhenTraineeNotFound() {
        final var username = "john.doe";
        final var trainerEntity = new TrainerEntity();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.addTrainer(username, trainerEntity));
        verify(traineeRepository).findByUserUsername(username);
    }

    @Test
    void getTraineeProfile_shouldReturnProfile() {
        final var username = "john.doe";
        final var traineeEntity = new TraineeEntity();
        final var trainee = new Trainee();
        final var expected = mock(GetTraineeProfileResponse.class);
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(traineeMapper.toTrainee(traineeEntity)).thenReturn(trainee);
        when(traineeMapper.toGetTraineeProfileResponse(trainee, List.of())).thenReturn(expected);
        final var result = traineeService.getTraineeProfile(username);

        assertSame(expected, result);
        verify(traineeMapper).toGetTraineeProfileResponse(trainee, List.of());
    }

    @Test
    void getNotAssignedTrainersResponse_shouldReturnResponse() {
        final var username = "john.doe";
        final var traineeEntity = new TraineeEntity();
        final var trainerEntity = new TrainerEntity();
        final var trainer = new Trainer();
        final var trainerResponse = new TrainerProfileResponse();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findNotAssignedTrainers(username)).thenReturn(List.of(trainerEntity));
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(trainer);
        when(trainerMapper.toTrainerProfileResponse(trainer)).thenReturn(trainerResponse);
        final var result = traineeService.getNotAssignedTrainersResponse(username);

        assertNotNull(result);
        verify(trainerMapper).toTrainer(trainerEntity);
        verify(trainerMapper).toTrainerProfileResponse(trainer);
    }

    @Test
    void updateTraineeTrainers_shouldReturnUpdatedTrainersResponse() {
        final var username = "john.doe";
        final var trainerUsername = "jane.smith";
        final var traineeEntity = new TraineeEntity();
        final var trainerEntity = new TrainerEntity();
        final var trainerResponse = new TrainerProfileResponse();
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findByUserUsernameIn(Set.of(trainerUsername))).thenReturn(List.of(trainerEntity));
        when(trainerMapper.toTrainer(trainerEntity)).thenReturn(new Trainer());
        when(trainerMapper.toTrainerProfileResponse(trainerEntity)).thenReturn(trainerResponse);
        final var result = traineeService.updateTraineeTrainers(username, List.of(trainerUsername));

        assertNotNull(result);
        assertEquals(Set.of(trainerEntity), traineeEntity.getTrainers());
        verify(trainerMapper).toTrainerProfileResponse(trainerEntity);
    }

    @Test
    void updateTraineeProfile_shouldReturnUpdatedProfile() {
        final var username = "john.doe";
        final var request = mock(UpdateTraineeProfileRequest.class);
        final var oldTrainee = new Trainee();
        oldTrainee.setId(UUID.randomUUID());
        oldTrainee.setUsername(username);
        final var updatedTrainee = new Trainee();
        updatedTrainee.setUsername(username);
        final var traineeEntity = new TraineeEntity();
        traineeEntity.setUser(new UserEntity());
        traineeEntity.setTrainers(new HashSet<>());
        final var expected = mock(UpdateTraineeResponse.class);
        when(traineeMapper.toTrainee(request)).thenReturn(updatedTrainee);
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(traineeEntity));
        when(traineeRepository.save(traineeEntity)).thenReturn(traineeEntity);
        when(traineeMapper.toTrainee(traineeEntity)).thenReturn(oldTrainee, updatedTrainee);
        when(traineeMapper.toUpdateTraineeResponse(updatedTrainee, List.of())).thenReturn(expected);
        final var result = traineeService.updateTraineeProfile(username, request);

        assertSame(expected, result);
        assertEquals(oldTrainee.getId(), updatedTrainee.getId());
        verify(traineeMapper).toTrainee(request);
        verify(traineeMapper).toUpdateTraineeResponse(updatedTrainee, List.of());
    }

    @Test
    void updateTraineeProfile_shouldThrowExceptionWhenTraineeNotFound() {
        final var username = "john.doe";
        final var request = mock(UpdateTraineeProfileRequest.class);
        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> traineeService.updateTraineeProfile(username, request));
        verify(traineeRepository).findByUserUsername(username);
        verifyNoInteractions(traineeMapper);
    }
}
