package com.task.gymproject.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseHealthIndicator implements HealthIndicator {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Health health() {
        try {
            jdbcTemplate.execute("SELECT 1");
            log.debug("Database health check passed");

            return Health.up()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("connection", "Available")
                    .build();

        } catch (Exception exception) {
            log.error("Database health check failed", exception);

            return Health.down(exception).build();
        }
    }
}
