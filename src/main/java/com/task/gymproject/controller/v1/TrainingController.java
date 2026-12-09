package com.task.gymproject.controller.v1;

import com.task.gymproject.dto.Training;
import com.task.gymproject.request.AddTrainingRequest;
import com.task.gymproject.service.api.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/training")
public class TrainingController {

    private final TrainingService trainingService;

    @Operation(summary = "Add a new training",
            description = "Creates a new training session for a trainee with the specified trainer, training name, date and duration")
    @ApiResponses(value = {@ApiResponse(responseCode = "201", description = "Training successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request or validation error"),
            @ApiResponse(responseCode = "404", description = "Trainee or trainer not found"),
            @ApiResponse(responseCode = "409", description = "Conflict while creating training")
    })
    @PostMapping("/add")
    public ResponseEntity<Void> addTraining(@Valid @RequestBody final AddTrainingRequest request) {
        final var training = new Training(UUID.randomUUID(),
                request.getTraineeUsername(),
                request.getTrainerUsername(),
                request.getTrainingName(),
                request.getTrainingDate(),
                request.getTrainingDuration());
        trainingService.createTraining(training);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
