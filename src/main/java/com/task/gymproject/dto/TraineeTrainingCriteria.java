package com.task.gymproject.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class TraineeTrainingCriteria {

    private LocalDate fromDate;

    private LocalDate toDate;

    private String trainerUsername;

    private TrainingType trainingType;

}
