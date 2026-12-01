package net.keeblekapa.craftnode.app;

import java.util.List;

public record LaunchOptions(boolean offlineRequested, boolean onlineRequested) {
    public static LaunchOptions parse(List<String> arguments) {
        boolean offline = arguments.stream().anyMatch("--offline"::equalsIgnoreCase);
        boolean online = arguments.stream().anyMatch("--online"::equalsIgnoreCase);
        if (offline && online) {
            throw new IllegalArgumentException("--offline and --online cannot be used together");
        }
        return new LaunchOptions(offline, online);
    }
}

