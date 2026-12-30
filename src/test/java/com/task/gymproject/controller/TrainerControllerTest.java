package com.task.gymproject.controller;

import com.task.gymproject.controller.v1.TrainerController;
import com.task.gymproject.dto.Trainer;
import com.task.gymproject.entity.Role;
import com.task.gymproject.request.*;
import com.task.gymproject.response.*;
import com.task.gymproject.security.JwtService;
import com.task.gymproject.service.api.TrainerService;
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
class TrainerControllerTest {

    @Mock
    private TrainerService trainerService;

    @Mock
    private UserService userService;

    @Mock
    private TrainingService trainingService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private TrainerController trainerController;

    @Test
    void shouldRegisterTrainer() {
        final var request = mock(TrainerRegistrationRequest.class);
        final var trainer = mock(Trainer.class);
        when(request.getFirstName()).thenReturn("John");
        when(request.getLastName()).thenReturn("Smith");
        when(trainerService.createTrainer(any(), any(), any())).thenReturn(trainer);
        when(trainer.getUsername()).thenReturn("john.smith");
        when(trainer.getPassword()).thenReturn("password");
        when(jwtService.generateToken("john.smith", Role.TRAINER)).thenReturn("jwt-token");
        final var response = trainerController.registerTrainer(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("john.smith", response.getBody().getUsername());
        assertEquals("password", response.getBody().getPassword());
        assertEquals("jwt-token", response.getBody().getToken());
        assertEquals("Bearer", response.getBody().getTokenType());
        verify(trainerService).createTrainer(any(), any(), any());
        verify(jwtService).generateToken("john.smith", Role.TRAINER);
    }

    @Test
    void shouldGetTrainerProfile() {
        final var request = mock(GetUserProfileRequest.class);
        final var profileResponse = mock(GetTrainerProfileResponse.class);
        when(request.getUsername()).thenReturn("john.smith");
        when(trainerService.getTrainerProfile("john.smith")).thenReturn(profileResponse);

        final var response = trainerController.getTrainerProfile(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(profileResponse, response.getBody());
        verify(trainerService).getTrainerProfile("john.smith");
    }

    @Test
    void shouldChangeTrainerStatus() {
        final var username = "john.smith";
        final var response = trainerController.changeTrainerStatus(username);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(userService).isActiveChange(username);
    }

    @Test
    void shouldUpdateTrainerProfile() {
        final var username = "john.smith";
        final var request = mock(UpdateTrainerProfileRequest.class);
        final var updateResponse = mock(UpdateTrainerResponse.class);
        when(trainerService.updateTrainerProfile(username, request)).thenReturn(updateResponse);
        final var response = trainerController.updateTrainerProfile(username, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(updateResponse, response.getBody());
        verify(trainerService).updateTrainerProfile(username, request);
    }

    @Test
    void shouldGetTrainerTrainings() {
        final var username = "john.smith";
        final var request = mock(GetTrainerTrainingListRequest.class);
        final var trainingListResponse = mock(GetTrainingListResponseTrainer.class);
        when(trainingService.getTrainerTrainingList(username, request)).thenReturn(trainingListResponse);
        final var response = trainerController.getTrainerTrainings(username, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(trainingListResponse, response.getBody());
        verify(trainingService).getTrainerTrainingList(username, request);
    }
}
