package com.task.gymproject.controller.v1;

import com.task.gymproject.entity.Role;
import com.task.gymproject.request.*;
import com.task.gymproject.response.*;
import com.task.gymproject.security.JwtService;
import com.task.gymproject.service.api.TraineeService;
import com.task.gymproject.service.api.TrainingService;
import com.task.gymproject.service.api.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/trainee")
public class TraineeController {

    final private TraineeService traineeService;
    final private TrainingService trainingService;
    final private UserService userService;
    private final JwtService jwtService;

    @Operation(summary = "Register a new trainee",
            description = "Creates a trainee profile and generates username and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201",
                    description = "Trainee successfully registered",
                    content = @Content(schema = @Schema(implementation = RegistrationResponse.class))),
    })
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> registerTrainee(@Valid @RequestBody final TraineeRegistrationRequest request) {
        final var trainee = traineeService.createTrainee(request.getFirstName(),
                request.getLastName(),
                request.getDateOfBirth(),
                request.getAddress());

        final String token = jwtService.generateToken(trainee.getUsername(), Role.TRAINEE);
        return ResponseEntity.status(HttpStatus.CREATED).body(new RegistrationResponse(trainee.getUsername(), trainee.getPassword(), token, "Bearer"));
    }

    @Operation(summary = "Get trainee profile",
            description = "Retrieves trainee profile information, including assigned trainers")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainee profile successfully retrieved", content = @Content(schema = @Schema(implementation = GetTraineeProfileResponse.class))),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/profile")
    public ResponseEntity<GetTraineeProfileResponse> getTraineeProfile(@Valid @RequestBody final GetUserProfileRequest request) {

        return ResponseEntity.ok(traineeService.getTraineeProfile(request.getUsername()));
    }

    @Operation(summary = "Change trainee status",
            description = "Changes trainee activation status (activates or deactivates the trainee)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainee status successfully changed"),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PatchMapping("/status")
    public ResponseEntity<Void> changeTraineeStatus(@AuthenticationPrincipal final String username) {
        userService.isActiveChange(username);

        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Update trainee profile",
            description = "Updates trainee profile information, including personal details and activation status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Trainee profile successfully updated",
                    content = @Content(schema = @Schema(implementation = UpdateTraineeResponse.class))),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request or validation error"),
            @ApiResponse(responseCode = "409", description = "Conflict while updating trainee profile")
    })
    @PutMapping("/update")
    public ResponseEntity<UpdateTraineeResponse> updateTrainee(@AuthenticationPrincipal final String username,
                                                               @Valid @RequestBody final UpdateTraineeProfileRequest request) {

        return ResponseEntity.ok(traineeService.updateTraineeProfile(username, request));
    }

    @Operation(summary = "Delete trainee profile",
            description = "Deletes trainee profile by username")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainee profile successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteTrainee(@AuthenticationPrincipal final String username) {
        traineeService.deleteTrainee(username);

        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get not assigned trainers",
            description = "Retrieves a list of active trainers who are not currently assigned to the trainee")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of available trainers successfully retrieved",
                    content = @Content(schema = @Schema(implementation = GetNotAssignedOnTraineeTrainersResponse.class))),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/not-assigned-trainers")
    public ResponseEntity<GetNotAssignedOnTraineeTrainersResponse> getNotAssignedTrainers(@AuthenticationPrincipal final String username) {

        return ResponseEntity.ok(traineeService.getNotAssignedTrainersResponse(username));
    }

    @Operation(summary = "Update trainee trainers list",
            description = "Updates the list of trainers assigned to the trainee")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainee trainers list successfully updated",
                    content = @Content(
                            schema = @Schema(implementation = UpdateTraineesTrainersListResponse.class))),
            @ApiResponse(responseCode = "404", description = "Trainee or trainer not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request or invalid trainer assignment"),
            @ApiResponse(responseCode = "409", description = "Conflict while updating trainers list")
    })
    @PutMapping("/update-trainers")
    public ResponseEntity<UpdateTraineesTrainersListResponse> updateTrainersList(@AuthenticationPrincipal final String username,
                                                                                 @Valid @RequestBody final UpdateTraneesTrainerListRequest request) {

        return ResponseEntity.ok(traineeService.updateTraineeTrainers(username, request.getTrainersUsernames()));
    }

    @Operation(summary = "Get trainee training list",
            description = "Retrieves trainee training history with optional filtering by date range, trainer username and training type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainee training list successfully retrieved",
                    content = @Content(
                            schema = @Schema(implementation = GetTrainingListResponseTrainee.class))),
            @ApiResponse(responseCode = "404", description = "Trainee not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request or invalid filtering criteria")
    })
    @GetMapping("/trainings")
    public ResponseEntity<GetTrainingListResponseTrainee> getTraineeTrainings(@AuthenticationPrincipal final String username,
                                                                              @Valid @RequestBody final GetTraineeTrainingListRequest request) {

        return ResponseEntity.ok(trainingService.getTraineeTrainingList(username, request));
    }
}
