package net.keeblekapa.craftnode.infrastructure.persistence;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class AppDataPaths {
    private AppDataPaths() {
    }

    public static Path craftNodeDataDirectory() {
        return resolve(
                System.getProperty("os.name", ""),
                System.getenv(),
                Path.of(System.getProperty("user.home"))
        );
    }

    public static Path resolve(String osName, Map<String, String> environment, Path userHome) {
        Objects.requireNonNull(osName, "osName");
        Objects.requireNonNull(environment, "environment");
        Objects.requireNonNull(userHome, "userHome");
        String normalized = osName.toLowerCase(Locale.ROOT);
        if (normalized.contains("win")) {
            String appData = environment.get("APPDATA");
            if (appData != null && !appData.isBlank()) {
                return Path.of(appData).resolve("CraftNode");
            }
            return userHome.resolve("AppData").resolve("Roaming").resolve("CraftNode");
        }
        if (normalized.contains("mac")) {
            return userHome.resolve("Library").resolve("Application Support").resolve("CraftNode");
        }
        String xdgDataHome = environment.get("XDG_DATA_HOME");
        if (xdgDataHome != null && !xdgDataHome.isBlank()) {
            return Path.of(xdgDataHome).resolve("CraftNode");
        }
        return userHome.resolve(".local").resolve("share").resolve("CraftNode");
    }
}

