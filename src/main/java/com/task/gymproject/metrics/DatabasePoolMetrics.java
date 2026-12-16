package com.task.gymproject.metrics;

import com.zaxxer.hikari.HikariDataSource;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component
public class DatabasePoolMetrics {

    private static final double PERCENT_MULTIPLIER = 100.0;

    private final DataSource dataSource;

    public DatabasePoolMetrics(final DataSource dataSource, final MeterRegistry meterRegistry) {
        this.dataSource = dataSource;

        Gauge.builder("gym.db.pool.utilization", this, DatabasePoolMetrics::getPoolUtilization)
                .description("Percentage of used database connection pool capacity")
                .register(meterRegistry);
    }

    private double getPoolUtilization() {
        if (!(dataSource instanceof HikariDataSource hikariDataSource)) {
            return 0;
        }
        final var pool = hikariDataSource.getHikariPoolMXBean();
        if (pool == null || hikariDataSource.getMaximumPoolSize() <= 0) {
            return 0;
        }
        final var activeConnections = pool.getActiveConnections();
        final var maximumPoolSize = hikariDataSource.getMaximumPoolSize();

        return activeConnections / (double) maximumPoolSize * PERCENT_MULTIPLIER;
    }
}
