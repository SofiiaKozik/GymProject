package com.task.gymproject.repository.jpa;

import com.task.gymproject.entity.TrainerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrainerRepository extends JpaRepository<TrainerEntity, UUID> {

    Optional<TrainerEntity> findByUserUsername(final String username);

    List<TrainerEntity> findByUserUsernameIn(final Collection<String> usernames);

    @Query("""
        SELECT trainer
        FROM TrainerEntity trainer
        WHERE trainer.user.isActive = true
          AND trainer.user.username <> :traineeUsername
          AND NOT EXISTS (
              SELECT t
              FROM TraineeEntity trainee
              JOIN trainee.trainers t
              WHERE trainee.user.username = :traineeUsername
                AND t.id = trainer.id
          )
        """)
    List<TrainerEntity> findNotAssignedTrainers(@Param("traineeUsername") final String traineeUsername);
}
