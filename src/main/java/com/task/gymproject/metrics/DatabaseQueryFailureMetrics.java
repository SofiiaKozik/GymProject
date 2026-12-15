package com.task.gymproject.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class DatabaseQueryFailureMetrics {

    private final Counter queryFailures;

    public DatabaseQueryFailureMetrics(final MeterRegistry meterRegistry) {
        this.queryFailures = Counter.builder("gym.db.query.failures")
                .description("Total number of database operation failures")
                .register(meterRegistry);
    }

    public void incrementQueryFailures() {
        queryFailures.increment();
    }
}
