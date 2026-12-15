
package com.task.gymproject.health;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Status;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConnectionPoolHealthIndicatorTest {

    @Test
    void healthShouldReturnUnknownWhenDataSourceIsNotHikari() {
        final var dataSource = mock(DataSource.class);
        final var healthIndicator = new ConnectionPoolHealthIndicator(dataSource);
        final var health = healthIndicator.health();

        assert health != null;
        assertEquals(Status.UNKNOWN, health.getStatus());
        assertEquals("HikariCP is not configured", health.getDetails().get("reason"));
    }

    @Test
    void healthShouldReturnDownWhenConnectionPoolIsNotInitialized() {
        final var dataSource = mock(HikariDataSource.class);
        final var healthIndicator = new ConnectionPoolHealthIndicator(dataSource);
        when(dataSource.getHikariPoolMXBean()).thenReturn(null);
        final var health = healthIndicator.health();

        assert health != null;
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("Connection pool is not initialized", health.getDetails().get("reason"));
    }

    @Test
    void healthShouldReturnUpWhenThereAreNoWaitingThreads() {
        final var dataSource = mock(HikariDataSource.class);
        final var pool = mock(HikariPoolMXBean.class);
        final var healthIndicator = new ConnectionPoolHealthIndicator(dataSource);
        when(dataSource.getHikariPoolMXBean()).thenReturn(pool);
        when(pool.getActiveConnections()).thenReturn(3);
        when(pool.getIdleConnections()).thenReturn(5);
        when(pool.getTotalConnections()).thenReturn(8);
        when(pool.getThreadsAwaitingConnection()).thenReturn(0);
        final var health = healthIndicator.health();

        assertEquals(Status.UP, health.getStatus());
        assertEquals(3, health.getDetails().get("activeConnections"));
        assertEquals(5, health.getDetails().get("idleConnections"));
        assertEquals(8, health.getDetails().get("totalConnections"));
        assertEquals(0, health.getDetails().get("waitingThreads"));
    }

    @Test
    void healthShouldReturnDownWhenThereAreWaitingThreads() {
        final var dataSource = mock(HikariDataSource.class);
        final var pool = mock(HikariPoolMXBean.class);
        final var healthIndicator = new ConnectionPoolHealthIndicator(dataSource);
        when(dataSource.getHikariPoolMXBean()).thenReturn(pool);
        when(pool.getActiveConnections()).thenReturn(10);
        when(pool.getIdleConnections()).thenReturn(0);
        when(pool.getTotalConnections()).thenReturn(10);
        when(pool.getThreadsAwaitingConnection()).thenReturn(2);
        final var health = healthIndicator.health();

        assert health != null;
        assertEquals(Status.DOWN, health.getStatus());
        assertEquals(10, health.getDetails().get("activeConnections"));
        assertEquals(0, health.getDetails().get("idleConnections"));
        assertEquals(10, health.getDetails().get("totalConnections"));
        assertEquals(2, health.getDetails().get("waitingThreads"));
    }
}
