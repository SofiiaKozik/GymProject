package com.task.gymproject.health;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
@Slf4j
public class DiskSpaceHealthIndicator implements HealthIndicator {

    private static final long MINIMUM_FREE_SPACE = 100 * 1024 * 1024;

    @Override
    public Health health() {
        final var root = new File("/");
        final var freeSpace = root.getUsableSpace();
        if (freeSpace < MINIMUM_FREE_SPACE) {
            log.warn("Disk space health check failed. Free space: {} bytes", freeSpace);

            return Health.down()
                    .withDetail("freeSpace", freeSpace)
                    .withDetail("minimumRequired", MINIMUM_FREE_SPACE)
                    .build();
        }
        log.debug("Disk space health check passed. Free space: {} bytes", freeSpace);

        return Health.up()
                .withDetail("freeSpace", freeSpace)
                .build();
    }
}
