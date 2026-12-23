package com.task.gymproject.controller.v1;

import com.task.gymproject.request.ChangeLoginRequest;
import com.task.gymproject.request.LoginRequest;
import com.task.gymproject.response.AuthenticationResponse;
import com.task.gymproject.service.api.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody final LoginRequest request) {
        final var token = authenticationService.authenticate(request.getUsername(), request.getPassword());

        return ResponseEntity.ok(new AuthenticationResponse(token, "Bearer"));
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
    public ResponseEntity<Void> changeLogin(@AuthenticationPrincipal final String username,
                                            @Valid @RequestBody final ChangeLoginRequest request) {
        authenticationService.changeLogin(username, request.getOldPassword(), request.getNewPassword());

        return ResponseEntity.ok().build();
    }
}
