package com.task.gymproject.metrics;

import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

import java.sql.SQLException;

@Aspect
@Component
@RequiredArgsConstructor
public class DatabaseQueryFailureAspect {

    private final DatabaseQueryFailureMetrics metrics;

    @AfterThrowing(pointcut = "execution(* com.task.gymproject.repository..*(..))",
            throwing = "exception")
    public void countDatabaseFailures(final Throwable exception) {
        if (isDatabaseFailure(exception)) {
            metrics.incrementQueryFailures();
        }
    }

    private boolean isDatabaseFailure(final Throwable exception) {
        var cause = exception;
        while (cause != null) {
            if (cause instanceof DataAccessException
                    || cause instanceof PersistenceException
                    || cause instanceof SQLException) {
                return true;
            }
            if (cause.getCause() == cause) {
                break;
            }
            cause = cause.getCause();
        }

        return false;
    }
}
