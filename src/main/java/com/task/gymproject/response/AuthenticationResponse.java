package com.task.gymproject.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Authentication response")
public class AuthenticationResponse {

    @Schema(description = "JWT access token")
    private String token;

    @Schema(description = "Token type")
    private String tokenType;
}
