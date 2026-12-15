package com.task.gymproject.controller.v1;

import com.task.gymproject.response.GetTrainingsTypeListResponse;
import com.task.gymproject.service.api.TrainingTypesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/trainingtype")
public class TrainingTypeController {

    private final TrainingTypesService trainingTypesService;

    @Operation(summary = "Get training types list",
            description = "Retrieves a list of all available training types with their IDs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Training types list successfully retrieved",
                    content = @Content(
                            schema = @Schema(implementation = GetTrainingsTypeListResponse.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/list")
    public ResponseEntity<GetTrainingsTypeListResponse> getTrainingTypesList() {
        return ResponseEntity.ok(trainingTypesService.getAllTrainingTypesResponse());
    }
}
