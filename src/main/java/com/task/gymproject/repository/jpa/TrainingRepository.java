package com.task.gymproject.repository.jpa;

import com.task.gymproject.entity.TrainingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TrainingRepository extends JpaRepository<TrainingEntity, UUID> {

    @Query("""
        SELECT t
        FROM TrainingEntity t
        JOIN FETCH t.trainer tr
        JOIN FETCH tr.user trainerUser
        JOIN FETCH t.trainingType tt
        WHERE t.trainee.user.username = :username
          AND (:fromDate IS NULL OR t.trainingDate >= :fromDate)
          AND (:toDate IS NULL OR t.trainingDate <= :toDate)
          AND (:trainerUsername IS NULL OR
               LOWER(trainerUser.username) = LOWER(:trainerUsername))
          AND (:trainingType IS NULL OR
               LOWER(tt.trainingTypeName) = LOWER(:trainingType))
        ORDER BY t.trainingDate DESC
        """)
    List<TrainingEntity> findTraineeTrainings(@Param("username") final String username,
                                              @Param("fromDate") final LocalDate fromDate,
                                              @Param("toDate") final LocalDate toDate,
                                              @Param("trainerUsername") final String trainerUsername,
                                              @Param("trainingType") final String trainingType);

    @Query("""
        SELECT t
        FROM TrainingEntity t
        JOIN FETCH t.trainee tr
        JOIN FETCH tr.user traineeUser
        JOIN FETCH t.trainingType tt
        WHERE t.trainer.user.username = :username
          AND (:fromDate IS NULL OR t.trainingDate >= :fromDate)
          AND (:toDate IS NULL OR t.trainingDate <= :toDate)
          AND (:traineeUsername IS NULL OR
               LOWER(traineeUser.username) = LOWER(:traineeUsername))
        ORDER BY t.trainingDate DESC
        """)
    List<TrainingEntity> findTrainerTrainings(@Param("username") final String username,
                                              @Param("fromDate") final LocalDate fromDate,
                                              @Param("toDate") final LocalDate toDate,
                                              @Param("traineeUsername") final String traineeUsername);
}
