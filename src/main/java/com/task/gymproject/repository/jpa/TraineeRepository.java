package com.task.gymproject.repository.jpa;

import com.task.gymproject.entity.TraineeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TraineeRepository extends JpaRepository<TraineeEntity, UUID> {

    Optional<TraineeEntity> findByUserUsername(final String username);

}
