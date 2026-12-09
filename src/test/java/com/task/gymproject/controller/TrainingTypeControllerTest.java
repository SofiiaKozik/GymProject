
package com.task.gymproject.controller;

import com.task.gymproject.controller.v1.TrainingTypeController;
import com.task.gymproject.response.GetTrainingsTypeListResponse;
import com.task.gymproject.service.api.TrainingTypesService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingTypeControllerTest {

    @Mock
    private TrainingTypesService trainingTypesService;

    @InjectMocks
    private TrainingTypeController trainingTypeController;

    @Test
    void shouldGetAllTrainingTypes() {
        final var responseDto = mock(GetTrainingsTypeListResponse.class);
        when(trainingTypesService.getAllTrainingTypesResponse()).thenReturn(responseDto);
        final var response = trainingTypeController.getTrainingTypesList();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(responseDto, response.getBody());
        verify(trainingTypesService).getAllTrainingTypesResponse();
    }

    @Test
    void shouldReturnEmptyTrainingTypesList() {
        final var responseDto = new GetTrainingsTypeListResponse();
        when(trainingTypesService.getAllTrainingTypesResponse()).thenReturn(responseDto);
        final var response = trainingTypeController.getTrainingTypesList();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(responseDto, response.getBody());
        verify(trainingTypesService).getAllTrainingTypesResponse();
    }
}
