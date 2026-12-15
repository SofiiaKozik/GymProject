package com.task.gymproject.health;

import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component
@RequiredArgsConstructor
@Slf4j
public class ConnectionPoolHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;

    @Override
    public Health health() {
        if (!(dataSource instanceof HikariDataSource hikariDataSource)) {
            return Health.unknown()
                    .withDetail("reason", "HikariCP is not configured")
                    .build();
        }
        final var pool = hikariDataSource.getHikariPoolMXBean();
        if (pool == null) {
            return Health.down()
                    .withDetail("reason", "Connection pool is not initialized")
                    .build();
        }
        final var activeConnections = pool.getActiveConnections();
        final var idleConnections = pool.getIdleConnections();
        final var totalConnections = pool.getTotalConnections();
        final var waitingThreads = pool.getThreadsAwaitingConnection();
        log.debug("Connection pool health check. Active: {}, Idle: {}, Total: {}, Waiting: {}",
                activeConnections, idleConnections, totalConnections, waitingThreads);
        final var health = waitingThreads > 0
                ? Health.down()
                : Health.up();
        return health
                .withDetail("activeConnections", activeConnections)
                .withDetail("idleConnections", idleConnections)
                .withDetail("totalConnections", totalConnections)
                .withDetail("waitingThreads", waitingThreads)
                .build();
    }
}
