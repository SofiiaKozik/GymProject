package com.task.gymproject.repository.jpa;

import com.task.gymproject.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findUserByUsername(final String username);


    @Modifying
    @Query(value = """
        UPDATE users
        SET failed_login_attempts =
            CASE
                WHEN locked_until IS NOT NULL
                     AND locked_until <= :now
                THEN 1
                ELSE failed_login_attempts + 1
            END,
            locked_until =
            CASE
                WHEN locked_until IS NOT NULL
                     AND locked_until <= :now
                THEN NULL
                ELSE locked_until
            END
        WHERE username = :username
          AND (locked_until IS NULL OR locked_until <= :now)
        """, nativeQuery = true)
    int incrementFailedLoginAttempts(
            @Param("username") String username,
            @Param("now") Instant now);

    @Modifying
    @Query(value = """
        UPDATE users
        SET locked_until = :lockedUntil
        WHERE username = :username
          AND failed_login_attempts >= 3
          AND locked_until IS NULL
        """, nativeQuery = true)
    int lockUser(
            @Param("username") String username,
            @Param("lockedUntil") Instant lockedUntil);


    @Modifying
    @Query("""
            UPDATE UserEntity u
            SET u.failedLoginAttempts = 0,
                u.lockedUntil = NULL
            WHERE u.username = :username
            """)
    int resetFailedLoginAttempts(@Param("username") String username);

}
