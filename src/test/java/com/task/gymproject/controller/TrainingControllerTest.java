
package com.task.gymproject.controller;

import com.task.gymproject.controller.v1.TrainingController;
import com.task.gymproject.dto.Training;
import com.task.gymproject.request.AddTrainingRequest;
import com.task.gymproject.service.api.TrainingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    @Mock
    private TrainingService trainingService;

    @InjectMocks
    private TrainingController trainingController;

    @Test
    void shouldAddTraining() {
        final var request = mock(AddTrainingRequest.class);
        final var response = trainingController.addTraining(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNull(response.getBody());
        verify(trainingService).createTraining(any(Training.class));
    }

    @Test
    void shouldCreateTrainingWithCorrectData() {
        final var request = mock(AddTrainingRequest.class);
        final var trainingCaptor = ArgumentCaptor.forClass(Training.class);
        final var trainingDate = LocalDate.of(2026, 12, 8);
        when(request.getTraineeUsername()).thenReturn("trainee.one");
        when(request.getTrainerUsername()).thenReturn("trainer.one");
        when(request.getTrainingName()).thenReturn("Morning workout");
        when(request.getTrainingDate()).thenReturn(trainingDate);
        when(request.getTrainingDuration()).thenReturn(60);
        trainingController.addTraining(request);
        verify(trainingService).createTraining(trainingCaptor.capture());
        final var training = trainingCaptor.getValue();

        assertNotNull(training.getId());
        assertDoesNotThrow(() -> UUID.fromString(training.getId().toString()));
        assertEquals("trainee.one", training.getTraineeUsername());
        assertEquals("trainer.one", training.getTrainerUsername());
        assertEquals("Morning workout", training.getTrainingName());
        assertEquals(trainingDate, training.getTrainingDate());
        assertEquals(60, training.getDuration());
    }
}
