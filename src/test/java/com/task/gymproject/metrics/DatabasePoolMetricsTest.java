
package com.task.gymproject.metrics;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DatabasePoolMetricsTest {

    @Test
    void shouldCalculatePoolUtilization() {
        final var meterRegistry = new SimpleMeterRegistry();
        final var dataSource = mock(HikariDataSource.class);
        final var pool = mock(HikariPoolMXBean.class);
        when(dataSource.getHikariPoolMXBean()).thenReturn(pool);
        when(dataSource.getMaximumPoolSize()).thenReturn(10);
        when(pool.getActiveConnections()).thenReturn(7);
        new DatabasePoolMetrics(dataSource, meterRegistry);
        final var utilization = meterRegistry.get("gym.db.pool.utilization")
                .gauge()
                .value();

        assertEquals(70.0, utilization, 0.001);
    }

    @Test
    void shouldReturnZeroWhenPoolIsNotInitialized() {
        final var meterRegistry = new SimpleMeterRegistry();
        final var dataSource = mock(HikariDataSource.class);
        when(dataSource.getHikariPoolMXBean()).thenReturn(null);
        when(dataSource.getMaximumPoolSize()).thenReturn(10);
        new DatabasePoolMetrics(dataSource, meterRegistry);
        final var utilization = meterRegistry.get("gym.db.pool.utilization")
                .gauge()
                .value();

        assertEquals(0.0, utilization);
    }

    @Test
    void shouldReturnZeroWhenMaximumPoolSizeIsZero() {
        final var meterRegistry = new SimpleMeterRegistry();
        final var dataSource = mock(HikariDataSource.class);
        final var pool = mock(HikariPoolMXBean.class);
        when(dataSource.getHikariPoolMXBean()).thenReturn(pool);
        when(dataSource.getMaximumPoolSize()).thenReturn(0);
        new DatabasePoolMetrics(dataSource, meterRegistry);
        final var utilization = meterRegistry.get("gym.db.pool.utilization")
                .gauge()
                .value();

        assertEquals(0.0, utilization);
    }
}
