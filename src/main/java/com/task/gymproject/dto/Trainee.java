package com.task.gymproject.dto;

import jakarta.validation.constraints.Past;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Trainee extends User{

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private String address;

}
