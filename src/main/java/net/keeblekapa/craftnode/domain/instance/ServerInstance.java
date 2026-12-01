package net.keeblekapa.craftnode.domain.instance;

import net.keeblekapa.craftnode.domain.status.ExternalHostingState;
import net.keeblekapa.craftnode.domain.status.LocalHostingState;
import net.keeblekapa.craftnode.domain.status.ProcessState;

import java.util.Objects;

public record ServerInstance(
        InstanceId id,
        String name,
        ServerSoftware software,
        String minecraftVersion,
        int javaVersion,
        ProcessState processState,
        LocalHostingState localHostingState,
        ExternalHostingState externalHostingState,
        String localAddress,
        int onlinePlayers,
        int maximumPlayers
) {
    public ServerInstance {
        Objects.requireNonNull(id, "id");
        name = requireText(name, "name");
        Objects.requireNonNull(software, "software");
        minecraftVersion = requireText(minecraftVersion, "minecraftVersion");
        Objects.requireNonNull(processState, "processState");
        Objects.requireNonNull(localHostingState, "localHostingState");
        Objects.requireNonNull(externalHostingState, "externalHostingState");
        localAddress = requireText(localAddress, "localAddress");
        if (javaVersion < 8) {
            throw new IllegalArgumentException("javaVersion must be at least 8");
        }
        if (maximumPlayers < 1) {
            throw new IllegalArgumentException("maximumPlayers must be positive");
        }
        if (onlinePlayers < 0 || onlinePlayers > maximumPlayers) {
            throw new IllegalArgumentException("onlinePlayers must be between 0 and maximumPlayers");
        }
    }

    public ServerInstance withProcessState(ProcessState newState) {
        LocalHostingState nextLocalState = newState == ProcessState.RUNNING
                ? LocalHostingState.ACTIVE
                : newState == ProcessState.STOPPED || newState == ProcessState.CRASHED
                ? LocalHostingState.INACTIVE
                : localHostingState;
        int nextPlayerCount = newState == ProcessState.RUNNING ? onlinePlayers : 0;
        return new ServerInstance(
                id, name, software, minecraftVersion, javaVersion, newState,
                nextLocalState, externalHostingState, localAddress,
                nextPlayerCount, maximumPlayers
        );
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value.strip();
    }
}

