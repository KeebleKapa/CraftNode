package net.keeblekapa.craftnode.app;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaunchOptionsTest {
    @Test
    void supportsDeterministicOfflineLaunches() {
        LaunchOptions options = LaunchOptions.parse(List.of("--offline"));

        assertTrue(options.offlineRequested());
        assertFalse(options.onlineRequested());
    }

    @Test
    void rejectsConflictingConnectivityFlags() {
        assertThrows(
                IllegalArgumentException.class,
                () -> LaunchOptions.parse(List.of("--offline", "--online"))
        );
    }
}

