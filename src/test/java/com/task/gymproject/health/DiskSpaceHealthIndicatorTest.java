
package com.task.gymproject.health;

import org.junit.jupiter.api.Test;
import org.springframework.boot.health.contributor.Status;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class DiskSpaceHealthIndicatorTest {

    @Test
    void healthShouldReturnUpWhenFreeSpaceIsSufficient() {
        final var healthIndicator = new DiskSpaceHealthIndicator();
        final var health = healthIndicator.health();
        final var freeSpace = new File("/").getUsableSpace();

        assert health != null;
        assertEquals(Status.UP, health.getStatus());
        assertEquals(freeSpace, health.getDetails().get("freeSpace"));
    }

    @Test
    void healthShouldReturnDownWhenFreeSpaceIsInsufficient() {
        final var healthIndicator = new DiskSpaceHealthIndicator();
        final var health = healthIndicator.health();
        final var freeSpace = new File("/").getUsableSpace();

        if (freeSpace < 100 * 1024 * 1024) {
            assertEquals(Status.DOWN, health.getStatus());
            assertEquals(freeSpace, health.getDetails().get("freeSpace"));
            assertEquals(100 * 1024 * 1024, health.getDetails().get("minimumRequired"));
        } else {
            assertEquals(Status.UP, health.getStatus());
        }
    }
}
