
package com.task.gymproject.metrics;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseQueryFailureAspectTest {

    private SimpleMeterRegistry meterRegistry;
    private DatabaseQueryFailureAspect aspect;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        final var metrics = new DatabaseQueryFailureMetrics(meterRegistry);
        aspect = new DatabaseQueryFailureAspect(metrics);
    }

    @Test
    void shouldIncrementCounterWhenDatabaseExceptionOccurs() {
        final var exception = new DataAccessResourceFailureException("Database connection failed");
        aspect.countDatabaseFailures(exception);
        final var failures = meterRegistry.get("gym.db.query.failures")
                .counter()
                .count();

        assertEquals(1.0, failures);
    }

    @Test
    void shouldIncrementCounterWhenSqlExceptionOccurs() {
        final var exception = new SQLException("SQL execution failed");
        aspect.countDatabaseFailures(exception);
        final var failures = meterRegistry.get("gym.db.query.failures")
                .counter()
                .count();

        assertEquals(1.0, failures);
    }

    @Test
    void shouldIncrementCounterWhenDatabaseExceptionIsNested() {
        final var sqlException = new SQLException("Connection timeout");
        final var exception = new RuntimeException("Database operation failed", sqlException);
        aspect.countDatabaseFailures(exception);
        final var failures = meterRegistry.get("gym.db.query.failures")
                .counter()
                .count();

        assertEquals(1.0, failures);
    }

    @Test
    void shouldNotIncrementCounterForNonDatabaseException() {
        final var exception = new IllegalArgumentException("Invalid argument");
        aspect.countDatabaseFailures(exception);
        final var failures = meterRegistry.get("gym.db.query.failures")
                .counter()
                .count();

        assertEquals(0.0, failures);
    }

    @Test
    void shouldIncrementCounterOnlyOnceForOneException() {
        final var exception = new DataAccessResourceFailureException("Database unavailable");
        aspect.countDatabaseFailures(exception);
        final var failures = meterRegistry.get("gym.db.query.failures")
                .counter()
                .count();

        assertEquals(1.0, failures);
    }
}
