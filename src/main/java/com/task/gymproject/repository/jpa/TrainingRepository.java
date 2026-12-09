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
      AND t.trainingDate >= COALESCE(:fromDate, t.trainingDate)
      AND t.trainingDate <= COALESCE(:toDate, t.trainingDate)
      AND (:trainerUsername = '' OR
           LOWER(trainerUser.username) = :trainerUsername)
      AND (:trainingType = '' OR
           LOWER(tt.trainingTypeName) = :trainingType)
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
      AND t.trainingDate >= COALESCE(:fromDate, t.trainingDate)
      AND t.trainingDate <= COALESCE(:toDate, t.trainingDate)
      AND (:traineeUsername = '' OR
           LOWER(traineeUser.username) = :traineeUsername)
    ORDER BY t.trainingDate DESC
    """)
    List<TrainingEntity> findTrainerTrainings(@Param("username") final String username,
                                              @Param("fromDate") final LocalDate fromDate,
                                              @Param("toDate") final LocalDate toDate,
                                              @Param("traineeUsername") final String traineeUsername);
}
