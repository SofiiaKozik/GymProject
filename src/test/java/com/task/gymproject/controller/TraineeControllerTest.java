package com.task.gymproject.controller;

import com.task.gymproject.controller.v1.TraineeController;
import com.task.gymproject.dto.Trainee;
import com.task.gymproject.entity.Role;
import com.task.gymproject.request.*;
import com.task.gymproject.response.*;
import com.task.gymproject.security.JwtService;
import com.task.gymproject.service.api.TraineeService;
import com.task.gymproject.service.api.TrainingService;
import com.task.gymproject.service.api.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainingService trainingService;

    @Mock
    private UserService userService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private TraineeController traineeController;

    @Test
    void shouldRegisterTrainee() {
        final var request = mock(TraineeRegistrationRequest.class);
        final var trainee = mock(Trainee.class);
        final var token = "jwt-token";
        when(request.getFirstName()).thenReturn("John");
        when(request.getLastName()).thenReturn("Smith");
        when(traineeService.createTrainee(any(), any(), any(), any())).thenReturn(trainee);
        when(trainee.getUsername()).thenReturn("john.smith");
        when(trainee.getPassword()).thenReturn("password");
        when(jwtService.generateToken("john.smith", Role.TRAINEE)).thenReturn(token);

        final var response = traineeController.registerTrainee(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("john.smith", response.getBody().getUsername());
        assertEquals("password", response.getBody().getPassword());
        assertEquals(token, response.getBody().getToken());
        assertEquals("Bearer", response.getBody().getTokenType());
        verify(traineeService).createTrainee(any(), any(), any(), any());
        verify(jwtService).generateToken("john.smith", Role.TRAINEE);
    }

    @Test
    void shouldGetTraineeProfile() {
        final var request = mock(GetUserProfileRequest.class);
        final var profileResponse = mock(GetTraineeProfileResponse.class);
        when(request.getUsername()).thenReturn("john.smith");
        when(traineeService.getTraineeProfile("john.smith")).thenReturn(profileResponse);

        final var response = traineeController.getTraineeProfile(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(profileResponse, response.getBody());
        verify(traineeService).getTraineeProfile("john.smith");
    }

    @Test
    void shouldChangeTraineeStatus() {
        final var username = "john.smith";
        final var response = traineeController.changeTraineeStatus(username);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(userService).isActiveChange(username);
    }

    @Test
    void shouldUpdateTrainee() {
        final var username = "john.smith";
        final var request = mock(UpdateTraineeProfileRequest.class);
        final var updateResponse = mock(UpdateTraineeResponse.class);
        when(traineeService.updateTraineeProfile(username, request)).thenReturn(updateResponse);

        final var response = traineeController.updateTrainee(username, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(updateResponse, response.getBody());
        verify(traineeService).updateTraineeProfile(username, request);
    }

    @Test
    void shouldDeleteTrainee() {
        final var username = "john.smith";
        final var response = traineeController.deleteTrainee(username);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(traineeService).deleteTrainee(username);
    }

    @Test
    void shouldGetNotAssignedTrainers() {
        final var username = "john.smith";
        final var trainersResponse = mock(GetNotAssignedOnTraineeTrainersResponse.class);
        when(traineeService.getNotAssignedTrainersResponse(username)).thenReturn(trainersResponse);

        final var response = traineeController.getNotAssignedTrainers(username);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(trainersResponse, response.getBody());
        verify(traineeService).getNotAssignedTrainersResponse(username);
    }

    @Test
    void shouldUpdateTrainersList() {
        final var username = "john.smith";
        final var request = mock(UpdateTraneesTrainerListRequest.class);
        final var updateResponse = mock(UpdateTraineesTrainersListResponse.class);
        when(request.getTrainersUsernames()).thenReturn(java.util.List.of("trainer.one"));
        when(traineeService.updateTraineeTrainers(username, java.util.List.of("trainer.one")))
                .thenReturn(updateResponse);

        final var response = traineeController.updateTrainersList(username, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(updateResponse, response.getBody());
        verify(traineeService).updateTraineeTrainers(username, java.util.List.of("trainer.one"));
    }

    @Test
    void shouldGetTraineeTrainings() {
        final var username = "john.smith";
        final var request = mock(GetTraineeTrainingListRequest.class);
        final var trainingListResponse = mock(GetTrainingListResponseTrainee.class);
        when(trainingService.getTraineeTrainingList(username, request)).thenReturn(trainingListResponse);

        final var response = traineeController.getTraineeTrainings(username, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(trainingListResponse, response.getBody());
        verify(trainingService).getTraineeTrainingList(username, request);
    }
}
