package com.task.gymproject.controller.v1;

import com.task.gymproject.request.ChangeLoginRequest;
import com.task.gymproject.request.LoginRequest;
import com.task.gymproject.service.api.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @Operation(summary = "User authentication",
            description = "Authenticates a user using username and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User successfully authenticated"),
            @ApiResponse(responseCode = "401", description = "Invalid username or password"),
            @ApiResponse(responseCode = "400", description = "Invalid request or missing credentials")
    })
    @GetMapping("/login")
    public ResponseEntity<Void> login(@Valid @RequestBody final LoginRequest request) {
        authenticationService.authenticate(request.getUsername(), request.getPassword());

        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Change user password",
            description = "Changes the user's password after validating the current password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password successfully changed"),
            @ApiResponse(responseCode = "401", description = "Invalid username or current password"),
            @ApiResponse(responseCode = "400", description = "Invalid request or password validation failed"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/login")
    public ResponseEntity<Void> changeLogin(@Valid @RequestBody final ChangeLoginRequest request) {
        authenticationService.changeLogin(request.getUsername(), request.getOldPassword(), request.getNewPassword());

        return ResponseEntity.ok().build();
    }
}
