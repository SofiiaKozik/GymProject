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
@Schema(description = "Trainee information in trainee profile(First name,last name, username)")
public class TraineeProfileResponse {
    @Schema(description = "Username of trainer", example = "Jane.Doe")
    private String username;

    @Schema(description = "First name of trainer", example = "Jane")
    private String firstName;

    @Schema(description = "Last name of trainer", example = "Doe")
    private String lastName;
}
