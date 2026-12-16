
package com.task.gymproject.health;

import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Status;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DatabaseHealthIndicatorTest {

    @Test
    void healthShouldReturnUpWhenDatabaseIsAvailable() {
        final var jdbcTemplate = mock(JdbcTemplate.class);
        final var healthIndicator = new DatabaseHealthIndicator(jdbcTemplate);
        final var health = healthIndicator.health();

        assert health != null;
        assertEquals(Status.UP, health.getStatus());
        assertEquals("PostgreSQL", health.getDetails().get("database"));
        assertEquals("Available", health.getDetails().get("connection"));
        verify(jdbcTemplate).execute("SELECT 1");
    }

    @Test
    void healthShouldReturnDownWhenDatabaseIsUnavailable() {
        final var jdbcTemplate = mock(JdbcTemplate.class);
        final var healthIndicator = new DatabaseHealthIndicator(jdbcTemplate);
        final var exception = new RuntimeException("Database connection failed");

        doThrow(exception).when(jdbcTemplate).execute("SELECT 1");
        final var health = healthIndicator.health();

        assert health != null;
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals(exception.toString(), health.getDetails().get("error"));
        verify(jdbcTemplate).execute("SELECT 1");
    }
}
