package com.task.gymproject.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Trainer extends User{

    @NotNull(message = "Specialization is required")
    private TrainingType specialization;

}
