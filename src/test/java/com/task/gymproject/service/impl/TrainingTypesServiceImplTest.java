
package com.task.gymproject.service.impl;

import com.task.gymproject.dto.TrainingType;
import com.task.gymproject.entity.TrainingTypesEntity;
import com.task.gymproject.exeption.EntityNotFoundException;
import com.task.gymproject.mapper.TrainingTypeMapper;
import com.task.gymproject.repository.jpa.TrainingTypesRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingTypesServiceImplTest {

    @Mock
    private TrainingTypesRepository trainingTypesRepository;

    @Mock
    private TrainingTypeMapper trainingTypeMapper;

    @InjectMocks
    private TrainingTypesServiceImpl trainingTypesService;

    @Test
    void getTrainingType_shouldReturnTrainingType_whenTypeExists() {
        final var trainingType = TrainingType.YOGA;
        final var expected = new TrainingTypesEntity();
        when(trainingTypesRepository.findByTrainingTypeName(trainingType.name())).thenReturn(Optional.of(expected));
        final var actual = trainingTypesService.getTrainingType(trainingType);

        assertSame(expected, actual);
        verify(trainingTypesRepository).findByTrainingTypeName(trainingType.name());
    }

    @Test
    void getTrainingType_shouldThrowException_whenTypeDoesNotExist() {
        final var trainingType = TrainingType.YOGA;
        when(trainingTypesRepository.findByTrainingTypeName(trainingType.name())).thenReturn(Optional.empty());
        final var exception = assertThrows(EntityNotFoundException.class, () -> trainingTypesService.getTrainingType(trainingType));

        assertEquals("Training type not found: " + trainingType, exception.getMessage());
        verify(trainingTypesRepository).findByTrainingTypeName(trainingType.name());
    }

    @Test
    void getAllTrainingTypes_shouldReturnAllTrainingTypes() {
        final var expected = List.of(new TrainingTypesEntity(), new TrainingTypesEntity());
        when(trainingTypesRepository.findAll()).thenReturn(expected);
        final var actual = trainingTypesService.getAllTrainingTypes();

        assertEquals(expected, actual);
        verify(trainingTypesRepository).findAll();
    }

    @Test
    void getAllTrainingTypesResponse_shouldReturnResponse() {
        final var trainingTypes = List.of(new TrainingTypesEntity(), new TrainingTypesEntity());
        final var profiles = List.of(mock(Object.class), mock(Object.class));
        when(trainingTypesRepository.findAll()).thenReturn(trainingTypes);
        doReturn(profiles).when(trainingTypeMapper).toProfileResponseList(trainingTypes);
        final var actual = trainingTypesService.getAllTrainingTypesResponse();

        assertNotNull(actual);
        assertEquals(profiles, actual.getTrainingTypeProfiles());
        verify(trainingTypesRepository).findAll();
        verify(trainingTypeMapper).toProfileResponseList(trainingTypes);
    }

    @Test
    void getAllTrainingTypesResponse_shouldReturnEmptyResponseWhenNoTypesExist() {
        final var trainingTypes = List.<TrainingTypesEntity>of();
        final var profiles = List.of();
        when(trainingTypesRepository.findAll()).thenReturn(trainingTypes);
        doReturn(profiles).when(trainingTypeMapper).toProfileResponseList(trainingTypes);
        final var actual = trainingTypesService.getAllTrainingTypesResponse();

        assertNotNull(actual);
        verify(trainingTypesRepository).findAll();
        verify(trainingTypeMapper).toProfileResponseList(trainingTypes);
    }
}
