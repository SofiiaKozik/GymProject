package com.task.gymproject.controller.v1;

import com.task.gymproject.entity.Role;
import com.task.gymproject.request.GetTrainerTrainingListRequest;
import com.task.gymproject.request.GetUserProfileRequest;
import com.task.gymproject.request.TrainerRegistrationRequest;
import com.task.gymproject.request.UpdateTrainerProfileRequest;
import com.task.gymproject.response.GetTrainerProfileResponse;
import com.task.gymproject.response.GetTrainingListResponseTrainer;
import com.task.gymproject.response.RegistrationResponse;
import com.task.gymproject.response.UpdateTrainerResponse;
import com.task.gymproject.security.JwtService;
import com.task.gymproject.service.api.TrainerService;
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
@RequestMapping("/api/v1/trainer")
public class TrainerController {

    private final TrainerService trainerService;
    private final UserService userService;
    private final TrainingService trainingService;
    private final JwtService jwtService;

    @Operation(summary = "Register a new trainer",
            description = "Creates a trainer profile and generates username and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201",
                    description = "Trainer successfully registered",
                    content = @Content(
                            schema = @Schema(implementation = RegistrationResponse.class))),
    })
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> registerTrainer(@Valid @RequestBody final TrainerRegistrationRequest request) {
        final var trainer = trainerService.createTrainer(request.getFirstName(),
                request.getLastName(),
                request.getTrainingType());
        final var token = jwtService.generateToken(trainer.getUsername(), Role.TRAINER);

        return ResponseEntity.status(HttpStatus.CREATED).body(new RegistrationResponse(trainer.getUsername(), trainer.getPassword(), token, "Bearer"));
    }

    @Operation(summary = "Get trainer profile",
            description = "Retrieves trainer profile information, including assigned trainees")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainer profile successfully retrieved",
                    content = @Content(
                            schema = @Schema(implementation = GetTrainerProfileResponse.class))),
            @ApiResponse(responseCode = "404", description = "Trainer not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/profile")
    public ResponseEntity<GetTrainerProfileResponse> getTrainerProfile(@Valid @RequestBody final GetUserProfileRequest request) {

        return ResponseEntity.ok(trainerService.getTrainerProfile(request.getUsername()));
    }

    @Operation(summary = "Change trainer status",
            description = "Changes trainer activation status (activates or deactivates the trainer)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainer status successfully changed"),
            @ApiResponse(responseCode = "404", description = "Trainer not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PatchMapping("/status")
    public ResponseEntity<Void> changeTrainerStatus(@AuthenticationPrincipal final String username) {
        userService.isActiveChange(username);

        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Update trainer profile",
            description = "Updates trainer profile information, including personal details, specialization and activation status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainer profile successfully updated",
                    content = @Content(
                            schema = @Schema(implementation = UpdateTrainerResponse.class))),
            @ApiResponse(responseCode = "404", description = "Trainer not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request or validation error"),
            @ApiResponse(responseCode = "409", description = "Conflict while updating trainer profile")
    })
    @PutMapping("/update")
    public ResponseEntity<UpdateTrainerResponse> updateTrainerProfile(@AuthenticationPrincipal final String username,
                                                                      @Valid @RequestBody final UpdateTrainerProfileRequest request) {

        return ResponseEntity.ok(trainerService.updateTrainerProfile(username, request));
    }

    @Operation(summary = "Get trainer training list",
            description = "Retrieves the trainer's training sessions filtered by optional date range and trainee username")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Training list successfully retrieved",
                    content = @Content(
                            schema = @Schema(implementation = GetTrainingListResponseTrainer.class))),
            @ApiResponse(responseCode = "404", description = "Trainer not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters or filtering criteria")
    })
    @GetMapping("/trainings")
    public ResponseEntity<GetTrainingListResponseTrainer> getTrainerTrainings(@AuthenticationPrincipal final String username,
                                                                              @Valid @RequestBody final GetTrainerTrainingListRequest request) {

        return ResponseEntity.ok(trainingService.getTrainerTrainingList(username, request));
    }
}
