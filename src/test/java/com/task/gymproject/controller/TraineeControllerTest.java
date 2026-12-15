
package com.task.gymproject.controller;

import com.task.gymproject.controller.v1.TraineeController;
import com.task.gymproject.dto.Trainee;
import com.task.gymproject.request.*;
import com.task.gymproject.response.*;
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

    @InjectMocks
    private TraineeController traineeController;

    @Test
    void shouldRegisterTrainee() {
        final var request = mock(TraineeRegistrationRequest.class);
        final var trainee = mock(Trainee.class);
        when(request.getFirstName()).thenReturn("John");
        when(request.getLastName()).thenReturn("Smith");
        when(traineeService.createTrainee(any(), any(), any(), any())).thenReturn(trainee);
        when(trainee.getUsername()).thenReturn("john.smith");
        when(trainee.getPassword()).thenReturn("password");
        final var response = traineeController.registerTrainee(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("john.smith", response.getBody().getUsername());
        assertEquals("password", response.getBody().getPassword());
        verify(traineeService).createTrainee(any(), any(), any(), any());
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
        final var request = mock(GetUserProfileRequest.class);
        when(request.getUsername()).thenReturn("john.smith");
        final var response = traineeController.changeTraineeStatus(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(userService).isActiveChange("john.smith");
    }

    @Test
    void shouldUpdateTrainee() {
        final var request = mock(UpdateTraineeProfileRequest.class);
        final var updateResponse = mock(UpdateTraineeResponse.class);
        when(traineeService.updateTraineeProfile(request)).thenReturn(updateResponse);
        final var response = traineeController.updateTrainee(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(updateResponse, response.getBody());
        verify(traineeService).updateTraineeProfile(request);
    }

    @Test
    void shouldDeleteTrainee() {
        final var request = mock(GetUserProfileRequest.class);
        when(request.getUsername()).thenReturn("john.smith");
        final var response = traineeController.deleteTrainee(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(traineeService).deleteTrainee("john.smith");
    }

    @Test
    void shouldGetNotAssignedTrainers() {
        final var request = mock(GetUserProfileRequest.class);
        final var trainersResponse = mock(GetNotAssignedOnTraineeTrainersResponse.class);
        when(request.getUsername()).thenReturn("john.smith");
        when(traineeService.getNotAssignedTrainersResponse("john.smith")).thenReturn(trainersResponse);
        final var response = traineeController.getNotAssignedTrainers(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(trainersResponse, response.getBody());
        verify(traineeService).getNotAssignedTrainersResponse("john.smith");
    }

    @Test
    void shouldUpdateTrainersList() {
        final var request = mock(UpdateTraneesTrainerListRequest.class);
        final var updateResponse = mock(UpdateTraineesTrainersListResponse.class);
        when(request.getUsername()).thenReturn("john.smith");
        when(request.getTrainersUsernames()).thenReturn(java.util.List.of("trainer.one"));
        when(traineeService.updateTraineeTrainers("john.smith", java.util.List.of("trainer.one")))
                .thenReturn(updateResponse);
        final var response = traineeController.updateTrainersList(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(updateResponse, response.getBody());
        verify(traineeService).updateTraineeTrainers("john.smith", java.util.List.of("trainer.one"));
    }

    @Test
    void shouldGetTraineeTrainings() {
        final var request = mock(GetTraineeTrainingListRequest.class);
        final var trainingListResponse = mock(GetTrainingListResponseTrainee.class);
        when(trainingService.getTraineeTrainingList(request)).thenReturn(trainingListResponse);
        final var response = traineeController.getTraineeTrainings(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(trainingListResponse, response.getBody());
        verify(trainingService).getTraineeTrainingList(request);
    }
}
