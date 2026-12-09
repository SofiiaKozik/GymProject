package com.task.gymproject.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Schema(description = "Error response")
public class ErrorResponse {

    @Schema(description = "Timestamp of the error", example = "2024-06-01T12:00:00")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP status code", example = "409")
    private int status;

    @Schema(description = "Error message", example = "User is already registered with another profile")
    private String error;

    @Schema(
            description = "Error message",
            example = "User is already registered with another profile"
    )
    private String message;

    @Schema(description = "Path of the request", example = "/api/users")
    private String path;

    @Schema(description = "Transaction ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private String transactionId;
}
