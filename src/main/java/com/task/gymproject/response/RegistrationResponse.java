package com.task.gymproject.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Credentials generated during registration")
public class RegistrationResponse {

    @Schema(description = "Generated username", example = "Jane.Doe")
    private String username;

    @Schema(description = "Generated password", example = "aB12cD34eF")
    private String password;

    @Schema(description = "Generated authentication token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;

    @Schema(description = "Type of the authentication token", example = "Bearer")
    private String tokenType;
}
