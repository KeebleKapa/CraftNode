package net.keeblekapa.craftnode.infrastructure;

import net.keeblekapa.craftnode.infrastructure.persistence.AppDataPaths;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppDataPathsTest {
    @Test
    void resolvesWindowsRoamingApplicationData() {
        Path path = AppDataPaths.resolve(
                "Windows 11",
                Map.of("APPDATA", "C:\\Users\\Alex\\AppData\\Roaming"),
                Path.of("C:\\Users\\Alex")
        );

        assertEquals(
                Path.of("C:\\Users\\Alex\\AppData\\Roaming").resolve("CraftNode"),
                path
        );
    }

    @Test
    void resolvesMacApplicationSupport() {
        Path path = AppDataPaths.resolve(
                "Mac OS X",
                Map.of(),
                Path.of("/Users/alex")
        );

        assertEquals(
                Path.of("/Users/alex/Library/Application Support/CraftNode"),
                path
        );
    }
}

