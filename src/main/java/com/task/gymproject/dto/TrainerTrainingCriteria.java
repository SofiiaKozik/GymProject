package com.task.gymproject.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class TrainerTrainingCriteria {

    private LocalDate fromDate;

    private LocalDate toDate;

    private String traineeUsername;

}
